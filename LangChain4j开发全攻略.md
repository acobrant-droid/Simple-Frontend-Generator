# LangChain4j 大模型应用开发全攻略

> 基于 `ccy_ai` 项目（Spring Boot 3.5 + LangChain4j 1.1 + DeepSeek）的完整开发复盘

---

## 目录

1. [项目架构全景](#1-项目架构全景)
2. [LangChain4j 核心机制](#2-langchain4j-核心机制)
3. [提示词工程实战](#3-提示词工程实战)
4. [对话记忆系统](#4-对话记忆系统)
5. [结构化输出与智能路由](#5-结构化输出与智能路由)
6. [工具调用 — Agent 模式](#6-工具调用--agent-模式)
7. [流式响应 SSE](#7-流式响应-sse)
8. [多模态支持](#8-多模态支持)
9. [可视化编辑架构](#9-可视化编辑架构)
10. [代码生成与保存管道](#10-代码生成与保存管道)
11. [网页截图系统](#11-网页截图系统)
12. [COS 对象存储集成](#12-cos-对象存储集成)
13. [代码下载功能](#13-代码下载功能)
14. [前后端通信全景](#14-前后端通信全景)
15. [关键设计决策与踩坑](#15-关键设计决策与踩坑)

---

## 1. 项目架构全景

### 1.1 技术栈

```
后端:  Spring Boot 3.5.13 + Java 21 + MyBatis-Flex
AI:    LangChain4j 1.10.0 + DeepSeek V4 Pro
存储:  MySQL 8.0 + Redis 7
前端:  Vue 3.5 + TypeScript + Ant Design Vue 4 + Vite
其他:  Selenium 4.33 + WebDriverManager 6.1 + Hutool 5.8
```

### 1.2 端口与路径

- 后端端口：`8123`
- 上下文路径：`/api`
- API 文档：`http://localhost:8123/api/doc.html`
- 前端开发端口：`5173`（Vite 默认，通过 proxy 访问后端）

### 1.3 核心包结构

```
com.ccyv1.ccy_ai/
├── ai/                    # LangChain4j AI 服务接口
│   ├── AiCodeGeneratorService.java        # AI 代码生成服务接口
│   ├── AiCodeGeneratorServiceFactory.java # AI 服务工厂
│   ├── AiCodeGenTypeRoutingService.java   # 智能路由接口
│   ├── model/enums/CodeGenTypeEnum.java   # 代码生成类型枚举
│   └── tools/              # AI 工具（Agent 模式）
│       ├── BaseTool.java                 # 工具基类
│       ├── FileWriteTool.java            # 文件写入
│       ├── FileReadTool.java             # 文件读取
│       ├── FileModifyTool.java           # 文件修改
│       ├── FileDirReadTool.java          # 目录读取
│       ├── FileDeleteTool.java           # 文件删除
│       └── ToolManager.java             # 工具管理器
├── core/                  # 核心业务编排
│   ├── AiCodeGeneratorFacade.java
│   ├── handler/StreamHandlerExecutor.java
│   ├── parser/CodeParserExecutor.java
│   └── saver/CodeFileSaverExecutor.java
├── controller/            # REST 控制器
│   ├── AppController.java               # 应用 CRUD + 部署 + 下载 + 重建
│   ├── ChatHistoryController.java       # 对话历史
│   ├── FileController.java              # 文件上传（图片→COS）
│   └── StaticResourceController.java    # 静态资源服务
├── service/
│   ├── AppService.java                  # 应用服务接口
│   ├── ChatHistoryService.java          # 对话历史服务
│   ├── ScreenshotService.java           # 截图服务接口
│   ├── ProjectDownloadService.java      # 代码下载服务接口
│   └── impl/                            # 服务实现
├── manager/              # 第三方平台管理层
│   └── CosManager.java   # COS 对象存储管理器
├── config/               # 配置类
│   └── CosClientConfig.java
└── utils/
    └── WebScreenshotUtils.java          # 网页截图工具
```

### 1.4 调用全景图

```
浏览器 Vue App
  │
  ├─ GET /api/app/chat/gen/code?appId=xxx&message=xxx (SSE 流式)
  │    └─ AppController.chatToGenCode()
  │         └─ AppServiceImpl.chatToGenCode()
  │              ├─ chatHistoryService.saveMessage()        # 存用户消息
  │              ├─ 检测 [图片]URL → 构造多模态 UserMessage
  │              ├─ 检测 选中元素信息 + VUE_PROJECT → 前缀加工具链指令
  │              └─ aiCodeGeneratorFacade.generateAndSaveCodeStream()
  │                   └─ AiCodeGeneratorServiceFactory.getAiCodeGeneratorService()
  │                        └─ AiServices.builder(接口.class)
  │                             .chatModel(model)               # HTML/MULTI_FILE
  │                             .streamingChatModel(model)      # 流式
  │                             .chatMemory(memory)             # 对话记忆
  │                             .tools(allTools)                # VUE_PROJECT
  │                             .build()
  │
  ├─ POST /api/app/add    # 创建应用 → AI 智能路由自动选类型
  ├─ POST /api/app/deploy  # 部署 → 异步生成封面截图
  ├─ GET /api/app/download/{appId}  # 下载代码 ZIP
  ├─ POST /api/app/rebuild # Vue 项目重建预览
  ├─ POST /api/file/upload  # 图片上传 → COS
  └─ /api/static/...        # 静态资源预览
```

---

## 2. LangChain4j 核心机制

### 2.1 核心思想：接口即实现

LangChain4j 的核心能力在于——**你只写一个 Java 接口，框架自动生成实现类并注入 Spring 容器**。你需要关心的只是三件事：定义行为（提示词）、定义输出格式（返回值类型）、注入依赖（ChatModel）。

**第一步：定义接口**

```java
public interface AiCodeGeneratorService {

    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(String userMessage);

    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    Flux<String> generateHtmlCodeStream(String userMessage);
}
```

这个接口有两个方法，分别对应**同步调用**和**流式响应**。它们的区别在于：
- `HtmlCodeResult generateHtmlCode(String)` — 等待 AI 完全生成后一次性返回
- `Flux<String> generateHtmlCodeStream(String)` — 逐 token 流式返回，用户能看到实时输出

注意两个方法的 `@SystemMessage` 指向同一个提示词文件。LangChain4j 会根据方法签名的返回类型自动区分调用方式。

**第二步：工厂类创建实现**

```java
@Configuration
public class AiCodeGeneratorServiceFactory {

    @Resource
    private ChatModel chatModel;

    public AiCodeGeneratorService getAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenType) {
        // 每个 appId 有独立的对话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .id(appId)
                .chatMemoryStore(redisChatMemoryStore)
                .maxMessages(20)
                .build();

        return switch (codeGenType) {
            case HTML, MULTI_FILE -> AiServices.builder(AiCodeGeneratorService.class)
                    .chatModel(chatModel)
                    .streamingChatModel(openAiStreamingChatModel)
                    .chatMemory(chatMemory)
                    .build();

            case VUE_PROJECT -> AiServices.builder(AiCodeGeneratorService.class)
                    .streamingChatModel(reasoningStreamingChatModel)
                    .chatMemoryProvider(memoryId -> chatMemory)
                    .tools(new FileWriteTool(), new FileReadTool(), ...)
                    .build();
        };
    }
}
```

关键细节：
- `.chatModel(chatModel)` 用于非流式调用
- `.streamingChatModel(openAiStreamingChatModel)` 用于流式调用
- `.chatMemory(chatMemory)` 注入对话记忆，按 appId 隔离
- `.tools(...)` 注入工具列表，AI 进入 Agent 模式

**第三步：调用**

```java
AiCodeGeneratorService service = factory.getAiCodeGeneratorService(appId, HTML);
HtmlCodeResult result = service.generateHtmlCode("做一个个人主页");
// result.getCode() → 完整的 HTML 代码
```

框架在运行时分析接口的注解和参数类型，生成一个动态代理对象。当你调用 `generateHtmlCode("做一个个人主页")` 时，代理对象会：
1. 读取 `@SystemMessage` 指定的提示词文件
2. 将用户消息和系统提示词组装为请求
3. 通过 `ChatModel` 调用 DeepSeek
4. 解析返回的 JSON/文本 → 映射到 `HtmlCodeResult` 对象
5. 返回结果

### 2.2 三个关键注解

| 注解 | 用途 | 例子 |
|------|------|------|
| `@SystemMessage` | 加载系统提示词，定义 AI 角色和行为规则 | `@SystemMessage(fromResource = "prompt/xxx.txt")` |
| `@UserMessage` | 标注哪个参数是用户输入 | `String generateCode(String userMessage)` 会自动识别 |
| `@MemoryId` | 告诉框架用哪个值作为对话记忆的 key | `@MemoryId long appId` |

### 2.3 Caffeine 缓存

工厂类用 Caffeine 缓存 AI 服务实例，避免每次请求都重建：

```java
private final Cache<String, AiCodeGeneratorService> serviceCache = Caffeine.newBuilder()
        .maximumSize(1000)
        .expireAfterWrite(Duration.ofMinutes(30))
        .build();

public AiCodeGeneratorService getAiCodeGeneratorService(long appId, CodeGenTypeEnum type) {
    String cacheKey = appId + "_" + type.getValue();
    return serviceCache.get(cacheKey, key -> createAiCodeGeneratorService(appId, type));
}
```

---

## 3. 提示词工程实战

### 3.1 提示词即程序

提示词承担了约束 AI 行为的核心职责。本项目有三种代码生成模式，每种对应一个独立的提示词文件：

- `codegen-html-system-prompt.txt` — 单页面 HTML 生成
- `codegen-multi-file-system-prompt.txt` — 多文件（HTML+CSS+JS）生成
- `codegen-vue-project-system-prompt.txt` — Vue 3 工程生成

### 3.2 HTML 提示词的关键约束

```text
你是一位资深的 Web 前端开发专家，精通 HTML、CSS 和原生 JavaScript。
你的任务是根据用户提供的网站描述，生成一个完整的单页面网站。

约束:
1. 技术栈: 只能使用 HTML、CSS 和原生 JavaScript。
2. 禁止外部依赖: 不允许使用任何外部 CSS 框架、JS 库或字体库。
3. 独立文件: CSS 内联在 <head> 的 <style> 标签内，JS 放在 </body> 前的 <script> 标签内。
4. 响应式设计: 使用 Flexbox 或 Grid 进行布局。
5. 内容填充: 图片使用 https://picsum.photos 占位。
6. 输出格式: 最多输出 1 个 HTML 代码块。

特别注意：在生成代码后，用户可能会提出修改要求。
1. 必须严格按照要求修改，不要额外修改用户要求之外的元素。
2. 确保只输出 1 个 HTML 代码块，包含完整页面代码。
```

每个约束解决一个具体问题：
- **禁止外部依赖** → 确保生成的代码能独立运行，不需要 CDN
- **单文件** → 方便下载和部署，不需要服务器配置
- **单代码块** → 后端 `HtmlCodeParser` 依赖只有一块 ` ```html ``` ` 的约定来解析
- **特别注意** → 编辑模式下防止 AI 只返回修改部分的代码（而非完整文件）

### 3.3 Vue 提示词的"特别注意"

```text
特别注意：
在生成代码后，用户可能会提出修改要求。
1. ❌ 禁止直接输出代码片段或完整文件来替代工具调用。
2. ❌ 禁止给用户口头修改建议而实际不调用工具。
3. ✅ 必须利用工具进行实际修改：
   - 先使用【目录读取工具】了解项目结构
   - 使用【文件读取工具】查看需要修改的文件
   - 使用【文件修改工具】进行精确替换
```

这些禁止项是为了对抗 LLM 的"偷懒"本能——AI 被训练成直接输出代码，而不是调用工具。必须用强烈的否定表述（❌）和明确的步骤指令（✅）来引导。

### 3.4 提示词与代码结构的关系

后端的 `CodeParserExecutor` 和 `CodeFileSaverExecutor` 严格依赖提示词中约定的输出格式：

```
HTML 模式:
  提示词约定: 输出 1 个 ```html 代码块
  HtmlCodeParser: 正则提取 ```html ... ``` 之间的内容
  HtmlCodeFileSaverTemplate: 写入 {codeGenType}_{appId}/index.html

MULTI_FILE 模式:
  提示词约定: 输出 1 ```html + 1 ```css + 1 ```javascript
  MultiFileCodeParser: 正则分别提取，存入 Files 列表
  MultiFileCodeFileSaverTemplate: 按文件名写入对应文件

VUE_PROJECT 模式:
  提示词约定: 通过 FileWriteTool 写入每个文件
  TokenStream + ToolExecutedMessage 捕获工具调用结果
```

---

## 4. 对话记忆系统

### 4.1 为什么需要对话记忆

没有记忆时：
```
用户: "把标题改成红色"
AI:   "好的，请告诉我你指的是哪个标题？你现在是什么代码？"
```

AI 不知道之前生成了什么代码，每次都是全新对话。

有记忆时：
```
[第1轮] 用户: "做一个博客" → AI: 返回完整 HTML
[第2轮] 用户: "把标题改成红色"
         AI: (看到记忆中第1轮的代码 + 第2轮的位置信息)
         → 精准定位到 h2.title 标签 → 修改 color: red
```

### 4.2 实现方案

```java
// 创建按 appId 隔离的对话记忆
RedisChatMemoryStore redisChatMemoryStore;  // Redis 持久化

MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
        .id(appId)                     // 隔离 key
        .chatMemoryStore(redisChatMemoryStore)
        .maxMessages(20)               // 保留最近 20 条消息
        .build();

// 从数据库加载历史对话到记忆中
chatHistoryService.loadChatHistoryToMemory(appId, chatMemory, 20);
```

**双重持久化**：
- Redis：LangChain4j 运行时读写的记忆，快速访问
- MySQL：ChatHistory 表，持久化所有对话记录，重启不丢失

### 4.3 对话历史表结构

```sql
chat_history (
  id BIGINT PRIMARY KEY,
  appId BIGINT,          -- 应用 ID
  userId BIGINT,         -- 用户 ID
  message TEXT,          -- 消息内容
  messageType VARCHAR,   -- USER / AI / TOOL
  createTime DATETIME
)
```

`loadChatHistoryToMemory` 方法在每次创建 AI 服务实例时执行，将数据库中该 appId 的历史对话注入到 Redis 记忆：

```java
public void loadChatHistoryToMemory(Long appId, ChatMemory chatMemory, int maxMessages) {
    List<ChatHistory> historyList = listRecentHistory(appId, maxMessages);
    for (ChatHistory record : historyList) {
        if (record.getMessageType().equals("USER")) {
            chatMemory.add(UserMessage.from(record.getMessage()));
        } else {
            chatMemory.add(AiMessage.from(record.getMessage()));
        }
    }
}
```

---

## 5. 结构化输出与智能路由

### 5.1 结构化输出

LangChain4j 可以直接把 AI 的 JSON 响应反序列化为 POJO：

```java
// 定义 POJO
@Data
public class HtmlCodeResult {
    private String code;        // AI 返回的 HTML 代码
    private String explanation; // AI 的解释说明
}

// 接口方法
@SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
HtmlCodeResult generateHtmlCode(String userMessage);
```

LangChain4j 会自动处理 JSON 反序列化。配置文件中需要：

```yaml
langchain4j:
  open-ai:
    chat-model:
      response-format: json_object  # 强制 AI 返回 JSON
```

### 5.2 枚举结构化输出 — AI 智能路由

更强大的是直接返回枚举类型：

```java
@SystemMessage(fromResource = "prompt/codegen-routing-system-prompt.txt")
CodeGenTypeEnum routeCodeGenType(String userPrompt);
```

AI 自动判断：
- "做一个个人介绍页面" → `HTML`
- "做一个公司官网，需要多个页面" → `MULTI_FILE`
- "做一个电商管理系统，需要路由和状态" → `VUE_PROJECT`

注意：枚举返回时需要注释掉 `response-format: json_object`，因为 DeepSeek 对枚举的 JSON 约束处理有时会出错。

### 5.3 智能路由在创建应用中的应用

```java
public Long createApp(AppAddRequest request, User loginUser) {
    CodeGenTypeEnum type = aiCodeGenTypeRoutingService.routeCodeGenType(request.getInitPrompt());
    App app = new App();
    app.setCodeGenType(type.getValue());
    // ... 其他字段
    this.save(app);
    return app.getId();
}
```

用户创建应用时不再需要手动选择模式，AI 根据初始提示词自动判断。

---

## 6. 工具调用 — Agent 模式

### 6.1 什么是 Agent 模式

普通模式：用户提问 → AI 回答（一次性完成）

Agent 模式：用户提问 → AI 思考 → 决定调用工具 → 拿到工具结果 → 再思考 → 可能再调工具 → 最终回答

```
普通模式:
  User: "修改 Resume.vue 中的教育背景"
  AI: "好的，你需要在 Resume.vue 文件中找到..."
  ❌ AI 只是口头建议，没有实际修改

Agent 模式:
  User: "修改 Resume.vue 中的教育背景"
  AI: → 调用 readFile("src/pages/Resume.vue")  ← 先看代码
      → 调用 modifyFile(...)                     ← 精确替换
      → "文件修改完成"
  ✅ AI 实际执行了修改
```

### 6.2 定义工具

每个工具类继承 `BaseTool`，使用 `@Tool` 注解标注可调用的方法：

```java
@Component
public class FileModifyTool extends BaseTool {

    @Tool("【修改的核心工具】用 newContent 精确替换文件中的 oldContent。" +
          "注意：必须先调用 readFile 读取文件确认 oldContent 存在")
    public String modifyFile(
            @P("文件的相对路径") String relativeFilePath,
            @P("要替换的旧内容") String oldContent,
            @P("替换后的新内容") String newContent,
            @ToolMemoryId Long appId    // 自动注入当前 appId
    ) {
        Path path = getProjectPath(appId).resolve(relativeFilePath);
        String original = Files.readString(path);
        if (!original.contains(oldContent)) {
            return "警告：文件中未找到要替换的内容";
        }
        String modified = original.replace(oldContent, newContent);
        Files.writeString(path, modified);
        return "文件修改成功: " + relativeFilePath;
    }
}
```

### 6.3 工具的关键注解

| 注解 | 用途 |
|------|------|
| `@Tool` | 标注方法为 AI 可调用的工具，描述文本直接影响 AI 调用意愿 |
| `@P` | 描述参数含义，AI 根据描述决定传什么值 |
| `@ToolMemoryId` | 自动注入当前 appId，用于路径隔离 |

### 6.4 工具描述的重要性

AI 是"读"工具描述来决定是否调用的。如果描述不够明确：

```java
// ❌ 模糊 — AI 可能不调用
@Tool("修改文件")
public String modifyFile(...)

// ✅ 明确 — 告诉 AI 使用时机和前置条件
@Tool("【修改的核心工具】用 newContent 精确替换文件中的 oldContent。" +
      "注意：必须先调用 readFile 读取文件确认 oldContent 存在")
public String modifyFile(...)
```

### 6.5 工具的安全防护

所有工具通过 `@ToolMemoryId Long appId` 实现路径隔离：

```java
private Path getProjectPath(Long appId) {
    String projectDirName = "vue_project_" + appId;
    return Paths.get(AppConstant.CODE_OUTPUT_ROOT_DIR, projectDirName);
}
```

FileDeleteTool 额外保护关键文件：

```java
private boolean isImportantFile(String fileName) {
    return Set.of("package.json", "vite.config.js", "index.html",
        "main.js", "App.vue").contains(fileName);
}
```

### 6.6 工具注册到 AI 服务

```java
case VUE_PROJECT -> AiServices.builder(AiCodeGeneratorService.class)
    .streamingChatModel(reasoningStreamingChatModel)
    .chatMemoryProvider(memoryId -> chatMemory)
    .tools(
        new FileWriteTool(),
        new FileReadTool(),
        new FileModifyTool(),
        new FileDirReadTool(),
        new FileDeleteTool()
    )
    .build();
```

`ToolManager` 自动发现所有 `BaseTool` Bean：

```java
@Component
public class ToolManager {
    @Resource
    private BaseTool[] tools;  // Spring 自动注入所有 BaseTool 实现

    @PostConstruct
    public void initTools() {
        for (BaseTool tool : tools) {
            toolMap.put(tool.getToolName(), tool);
        }
    }
}
```

### 6.7 防止 AI 不调工具的"三层防护"

```
第一层（提示词）：❌ 禁止直接输出代码，✅ 必须使用工具链
第二层（工具描述）：@Tool("【修改前必须先读取】") 引导 AI
第三层（运行时注入）：检测到编辑请求 → 消息前缀追加
    "【重要：这是一次编辑修改请求，你必须通过工具链完成！】"
```

---

## 7. 流式响应 SSE

### 7.1 服务端：Flux 流式输出

```java
// AiCodeGeneratorService 接口
@SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
Flux<String> generateHtmlCodeStream(String userMessage);

// AiCodeGeneratorFacade 处理流
public Flux<String> generateAndSaveCodeStream(String userMessage, type, appId) {
    Flux<String> codeStream = service.generateHtmlCodeStream(userMessage);
    return codeStream
        .doOnNext(chunk -> codeBuilder.append(chunk))   // 实时收集
        .doOnComplete(() -> {
            String completeCode = codeBuilder.toString();
            Object result = CodeParserExecutor.executeParser(completeCode, type);
            CodeFileSaverExecutor.executeSaver(result, type, appId);
        });
}
```

### 7.2 前端：EventSource 接收

```typescript
const generateCode = async (userMessage: string, aiMessageIndex: number) => {
    const url = `${API_BASE_URL}/app/chat/gen/code?appId=${appId}&message=${encodeURIComponent(userMessage)}`
    const eventSource = new EventSource(url, { withCredentials: true })

    eventSource.onmessage = (event) => {
        const parsed = JSON.parse(event.data)
        const content = parsed.d  // 后端包装在 { "d": "..." } 里
        fullContent += content
        messages.value[aiMessageIndex].content = fullContent  // 实时更新 UI
    }

    eventSource.addEventListener('done', () => {
        eventSource.close()
        updatePreview()  // 自动刷新预览
    })
}
```

### 7.3 服务端如何结束流

```java
return codeStream
    .map(chunk -> {
        Map<String, String> wrapper = Map.of("d", chunk);
        return ServerSentEvent.<String>builder()
                .data(JSONUtil.toJsonStr(wrapper))
                .build();
    })
    .concatWith(Mono.just(                     // 追加 done 事件
        ServerSentEvent.<String>builder()
                .event("done")
                .data("")
                .build()
    ));
```

### 7.4 Vue 流式工具调用处理

VUE_PROJECT 模式使用 TokenStream 而非 Flux：

```java
private Flux<String> processTokenStream(TokenStream tokenStream, Long appId) {
    return Flux.create(sink -> {
        tokenStream
            .onPartialResponse(partialResponse -> {
                // AI 的文本回复，逐 token 返回
                sink.next(JSONUtil.toJsonStr(new AiResponseMessage(partialResponse)));
            })
            .beforeToolExecution(exe -> {
                // AI 即将调用工具，告诉前端显示"正在读取文件..."
                sink.next(JSONUtil.toJsonStr(new ToolRequestMessage(exe.request())));
            })
            .onToolExecuted(exe -> {
                // 工具执行完毕，显示结果
                sink.next(JSONUtil.toJsonStr(new ToolExecutedMessage(exe)));
            })
            .onCompleteResponse(response -> sink.complete())
            .start();
    });
}
```

---

## 8. 多模态支持

### 8.1 架构

```
前端: 选图片 → POST /api/file/upload → COS 返回 URL
     → sendMessage 拼 [图片]URL

后端: chatToGenCode 检测 [图片]https://xxx 正则
     → 构造 UserMessage(TextContent + ImageContent.from(url))
     → 转发给 Facade → DeepSeek 直接从 URL 读取图片
```

### 8.2 后端关键代码

```java
// 正则匹配 [图片]https://xxx
Pattern IMAGE_PATTERN = Pattern.compile("\\[图片\\](https?://[^\\s]+)");
Matcher imageMatcher = IMAGE_PATTERN.matcher(message);

if (imageMatcher.find()) {
    String imageUrl = imageMatcher.group(1);
    String textContent = imageMatcher.replaceAll("").trim();

    // 构造多模态消息
    UserMessage userMsg = UserMessage.from(
        TextContent.from(textContent),
        ImageContent.from(imageUrl)  // DeepSeek 自己下载图片
    );

    codeStream = facade.generateAndSaveCodeStream(userMsg, type, appId);
} else {
    codeStream = facade.generateAndSaveCodeStream(message, type, appId);
}
```

### 8.3 AiCodeGeneratorService 多模态方法

LangChain4j 的多模态支持通过 `@UserMessage` 标注 `UserMessage` 类型参数实现：

```java
@SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
Flux<String> generateHtmlCodeStream(@UserMessage dev.langchain4j.data.message.UserMessage userMessage);
```

注意：`dev.langchain4j.service.UserMessage`（注解）和 `dev.langchain4j.data.message.UserMessage`（消息类）不同包，需用全限定名。

---

## 9. 可视化编辑架构

### 9.1 核心原理：iframe + postMessage

```
┌── 父页面 (Vue App) ──────────────────────────┐
│                                                │
│  对话区     iframe 预览区                       │
│  ┌─────┐   ┌──────────────────────┐            │
│  │     │   │  生成的网站            │            │
│  │     │   │  ┌────────────────┐  │            │
│  │     │   │  │ 被注入的编辑脚本  │  │  ← 同源注入
│  │     │   │  └────────────────┘  │            │
│  │     │   │        ↓             │            │
│  │     │   │   postMessage ───────│────→ 父页面 │
│  │     │   └──────────────────────┘            │
│  └─────┘                                       │
└────────────────────────────────────────────────┘
```

**同源是前提**：iframe 和父页面必须同源，才能通过 `iframe.contentWindow.document` 注入脚本。Vite 的 `/api` 代理确保了开发环境下静态资源和前端页面同源（都是 `localhost:5173`）。

### 9.2 注入脚本的核心逻辑

```javascript
// visualEditor.ts → injectEditScript() → 注入到 iframe
(function() {
    // 点击元素 → 选中（绿色边框）
    document.body.addEventListener('click', (event) => {
        const target = event.target;
        target.classList.add('edit-selected');

        const elementInfo = getElementInfo(target);
        window.parent.postMessage({
            type: 'ELEMENT_SELECTED',
            data: { elementInfo }
        }, '*');
    }, true);

    // 双击文字元素 → 进入编辑（橙色边框）
    document.body.addEventListener('dblclick', (event) => {
        const originalText = target.textContent.trim();
        target.contentEditable = 'true';
        target.focus();

        target.addEventListener('blur', () => {
            target.contentEditable = 'false';
            const newText = target.textContent.trim();
            if (newText !== originalText) {
                window.parent.postMessage({
                    type: 'ELEMENT_EDITED',
                    data: { editData: { oldText: originalText, newText, elementInfo } }
                }, '*');
            }
        });
    }, true);
})();
```

### 9.3 选择器生成算法

选择器是 AI 定位元素的"路径地址"。算法从被点击元素向上遍历 DOM 树：

```javascript
function generateSelector(element) {
    let current = element;
    const path = [];
    while (current && current !== document.body) {
        let selector = current.tagName.toLowerCase();  // div, h2, p...

        if (current.id) {
            selector += '#' + current.id;     // 有 ID 就锁定
            path.unshift(selector);
            break;
        }

        if (current.className) {
            const classes = current.className.split(' ')
                .filter(c => c && !c.startsWith('edit-'));  // 排除内部样式类
            selector += '.' + classes.join('.');
        }

        // nth-child 兜底：兄弟中排第几
        const siblings = Array.from(current.parentElement.children);
        const index = siblings.indexOf(current) + 1;
        selector += ':nth-child(' + index + ')';

        path.unshift(selector);
        current = current.parentElement;
    }
    return path.join(' > ');
}
```

示例输出：
```
div.card:nth-child(3) > div.section > h2.title
```

### 9.4 父页面处理

```typescript
// AppChatPage.vue
const visualEditor = new VisualEditor({
    // 点击选中
    onElementSelected: (elementInfo) => {
        selectedElementInfo.value = elementInfo
    },
    // 双击编辑
    onElementEdited: (data) => {
        editedElementData.value = data  // 展示确认面板
    }
})

// 逐条消息处理
if (selectedElementInfo.value) {
    let context = `\n\n选中元素信息：`
    context += `\n- 标签: ${info.tagName.toLowerCase()}`
    context += `\n- 选择器: ${info.selector}`
    context += `\n- 当前内容: ${info.textContent}`
    message += context
}
```

### 9.5 AI 定位源码的逻辑

AI 手里有**完整的源码**（在对话记忆中），你只需要给它两个线索：

1. **文本内容**（搜索关键词）：grep "放学后" → 只有一处匹配
2. **选择器**（结构确认）：验证匹配处的父级是 `.section`、祖级是 `.card`

AI 自己会调用 `readFile` 读文件，在代码中搜索定位。

### 9.6 三种修改路径

| 修改类型 | 触发方式 | AI 如何处理 |
|----------|---------|-----------|
| 文字修改 | 双击直接改 | 前端提交 oldText/newText → AI 精确替换 |
| 样式/布局 | 单击选中 + 打字描述 | AI 根据选择器+描述理解意图 |
| 图片替换 | 📷 上传图片 + 单击选中 | 多模态：AI 看到新图片内容 → 替换 src |

---

## 10. 代码生成与保存管道

### 10.1 完整管道

```
AI 输出 → CodeParserExecutor → CodeFileSaverExecutor → 磁盘文件
```

### 10.2 解析器执行器

根据 `CodeGenTypeEnum` 选择对应的解析器：

```java
public static Object executeParser(String aiOutput, CodeGenTypeEnum type) {
    return switch (type) {
        case HTML -> new HtmlCodeParser().parse(aiOutput);       // 提取 ```html ```
        case MULTI_FILE -> new MultiFileCodeParser().parse(aiOutput);  // 提取 3 个代码块
        default -> throw new BusinessException("不支持的解析类型");
    };
}
```

### 10.3 保存器执行器

```java
public static File executeSaver(Object parsedResult, CodeGenTypeEnum type, Long appId) {
    // 目标目录: tmp/code_output/{type}_{appId}/
    String dirPath = CODE_OUTPUT_ROOT_DIR + "/" + type + "_" + appId;

    return switch (type) {
        case HTML -> new HtmlCodeFileSaverTemplate().save(parsedResult, dirPath);
        case MULTI_FILE -> new MultiFileCodeFileSaverTemplate().save(parsedResult, dirPath);
    };
}
```

### 10.4 文件系统结构

```
tmp/
├── code_output/              # 源码目录
│   ├── html_456/
│   │   └── index.html
│   ├── multi_file_789/
│   │   ├── index.html
│   │   ├── style.css
│   │   └── script.js
│   └── vue_project_123/
│       ├── src/
│       ├── package.json
│       └── dist/              # 构建后才有
├── code_deploy/               # 部署目录
│   └── abCD12/                # deployKey
├── screenshots/               # 临时截图
└── uploads/                   # 临时上传
```

---

## 11. 网页截图系统

### 11.1 技术选型

选用 Selenium + WebDriverManager 而非 Playwright/Puppeteer：
- Java 技术栈：Selenium 有原生 Java 支持
- 稳定性：Selenium 是成熟框架，生态丰富
- WebDriverManager 自动管理 ChromeDriver 版本匹配

### 11.2 核心实现

```java
public class WebScreenshotUtils {
    private static final WebDriver webDriver;

    static {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");          // 无头模式
        options.addArguments("--no-sandbox");         // Docker 兼容
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1600,900");
        webDriver = new ChromeDriver(options);
    }

    public static String saveWebPageScreenshot(String webUrl) {
        webDriver.get(webUrl);
        waitForPageLoad(webDriver);           // 等待 JS 执行完毕
        byte[] screenshotBytes = ((TakesScreenshot) webDriver).getScreenshotAs(OutputType.BYTES);

        // 压缩到 30% 质量
        String compressedPath = compressImage(screenshotBytes);
        return compressedPath;
    }
}
```

### 11.3 截图流程

```
deployApp() 完成
  → generateAppScreenshotAsync()  // 虚拟线程异步
    → WebScreenshotUtils.saveWebPageScreenshot(deployUrl)
    → CosManager.uploadFile(key, compressedImage)
    → 更新 App.cover = cosUrl
    → 清理本地临时文件
```

---

## 12. COS 对象存储集成

### 12.1 配置

```yaml
cos:
  client:
    host: https://xxx.cos.ap-guangzhou.myqcloud.com
    secretId: AKIDxxx
    secretKey: xxx
    region: ap-guangzhou
    bucket: ccy-ai-xxx
```

### 12.2 CosClientConfig

```java
@Configuration
@ConfigurationProperties(prefix = "cos.client")
@Data
public class CosClientConfig {
    private String host, secretId, secretKey, region, bucket;

    @Bean
    public COSClient cosClient() {
        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig config = new ClientConfig(new Region(region));
        return new COSClient(cred, config);
    }
}
```

### 12.3 CosManager

```java
@Component
public class CosManager {
    @Resource private CosClientConfig config;
    @Resource private COSClient cosClient;

    public String uploadFile(String key, File file) {
        PutObjectRequest request = new PutObjectRequest(config.getBucket(), key, file);
        cosClient.putObject(request);
        return config.getHost() + key;  // 拼接访问 URL
    }
}
```

---

## 13. 代码下载功能

### 13.1 原理

```
GET /api/app/download/{appId}
  → 权限校验
  → 找到源码目录: tmp/code_output/{type}_{appId}/
  → Hutool ZipUtil.zip() 打包（过滤 node_modules 等）
  → 设置 Content-Disposition 头 → 流式输出 ZIP
```

### 13.2 文件过滤

```java
private static final Set<String> IGNORED_NAMES = Set.of(
    "node_modules", ".git", "dist", "build",
    ".DS_Store", ".env", "target", ".mvn", ".idea", ".vscode"
);
```

### 13.3 前端必须用 fetch 而非 Axios

```typescript
const response = await fetch(url, { method: 'GET', credentials: 'include' })
const blob = await response.blob()
const link = document.createElement('a')
link.href = URL.createObjectURL(blob)
link.download = fileName
link.click()
URL.revokeObjectURL(link.href)
```

用 Axios 会尝试 JSON 解析二进制数据导致文件损坏。

---

## 14. 前后端通信全景

本项目涉及四种通信方式，每种适用不同场景：

| 方式 | 方向 | 场景 | 特点 |
|------|------|------|------|
| **SSE (EventSource)** | 后端→前端 | AI 流式代码生成 | 单向流，自动重连 |
| **Axios (HTTP)** | 双向 | CRUD、部署、上传 | 请求-响应模型 |
| **fetch (原生)** | 双向 | 文件下载、图片上传 | 需要 Blob/FormData |
| **postMessage** | iframe↔父页面 | 可视化编辑元素选择 | 跨窗口通信 |

### 14.1 SSE 为什么适合 AI 流式输出

- EventSource 自动处理断线重连
- 单向推送，不需要前端轮询
- 后端用 `Flux<String>` 逐 token 推送，前端实时渲染

### 14.2 postMessage 的安全

```javascript
// ❌ 不安全
window.parent.postMessage(data, '*')

// ✅ 生产环境应指定 targetOrigin
window.parent.postMessage(data, 'https://your-domain.com')
```

当前开发环境用 `*`，生产需改为具体域名。

---

## 15. 关键设计决策与踩坑

### 15.1 为什么 appId 隔离对话记忆

多个应用共享一个 AI 服务实例，但每个应用有独立的对话历史。通过 `appId` 作为记忆 key 实现隔离：

```java
MessageWindowChatMemory.builder()
    .id(appId)  // 不同 appId → 不同的 Redis key
    .chatMemoryStore(redisChatMemoryStore)
    .build();
```

### 15.2 为什么 Caffeine 缓存 AI 服务

每次创建 AI 服务都需要读取提示词、加载历史、初始化工具，成本高。Caffeine 缓存避免重复创建：

```
第1次: appId=123, type=HTML → 创建新实例 → 存缓存
第2次: appId=123, type=HTML → 命中缓存 → 直接返回
第3次: appId=456, type=HTML → 新的 appId → 创建新实例
```

### 15.3 为什么 deployHost 要包含端口

```yaml
code:
  deploy-host: http://localhost:8123
```

而非 `http://localhost`。因为截图时 Selenium 访问的是 `deployHost + appUrl`，如果端口错误（默认 80），无头 Chrome 访问不到实际的静态资源。

### 15.4 为什么编辑消息要加前置指令

VUE_PROJECT 模式下，AI 有时会"偷懒"直接输出代码而不调用工具。通过后端在消息前追加强制指令来纠正：

```java
if (message.contains("选中元素信息") && codeGenType == VUE_PROJECT) {
    message = "【重要：这是一次编辑修改请求，你必须通过工具链完成，严禁直接输出代码！】\n" + message;
}
```

### 15.5 为什么选择器不考虑 Vue 组件行号

不传递具体行号，因为：
- 打包后的 Vue 代码行号和源码行号不一致
- AI 通过 grep 文本内容比定位行号更可靠
- 选择器提供了足够的结构信息用于验证

### 15.6 为什么双写（Redis + MySQL）对话记忆

- Redis：高性能读写，LangChain4j 框架存储对话记忆
- MySQL：持久化存储，应用重启后可加载回 Redis
- 这种模式保证了重启不丢失对话，也保证了运行时的高性能

### 15.7 提示词的特殊注意为什么这么写

AI 有"惯性"：训练数据中大量是"直接输出代码"的模式。为了让 AI 在编辑模式下切换为工具链模式，必须用强烈否定词：

```text
❌ 禁止直接输出代码片段或完整文件内容来替代工具调用
❌ 禁止给用户口头修改建议而实际不调用工具
❌ 禁止说"你需要在 xxx.vue 中修改"而不实际执行工具
```

单纯的"请使用工具"不够有力。

---

## 附录 A：快速开发检查清单

部署新功能的步骤：

1. **定义 AI 行为**：写提示词文件 `resources/prompt/xxx.txt`
2. **定义接口**：在 `AiCodeGeneratorService` 或新接口中添加 `@SystemMessage` 方法
3. **定义输出格式**：创建 POJO 类（如 `HtmlCodeResult`）
4. **实现代码解析器**：`CodeParser` 实现类，从 AI 输出中提取代码
5. **实现文件保存器**：`CodeFileSaverTemplate` 实现类，写入磁盘
6. **编写流处理器**：`StreamHandler` 实现类，处理不同类型的数据
7. **编写流执行器**：`StreamHandlerExecutor` 配置规则映射
8. **编写工厂方法**：在 `AiCodeGeneratorServiceFactory` 中注册
9. **编写 Service + Controller**：业务层 + API 层
10. **前端适配**：更新 `AppChatPage.vue`、`api/xxx.ts`

## 附录 B：常用命令

```bash
# 启动基础设施
docker-compose up -d

# 后端编译运行
./mvnw spring-boot:run

# 运行指定测试
./mvnw test -Dtest=CosManagerTest

# 前端开发服务器
cd ccy_ai_frontend && npm run dev

# 前端类型检查
cd ccy_ai_frontend && npx vue-tsc --noEmit
```

---

> 本文档基于 `ccy_ai` 项目实际开发过程撰写，涵盖 LangChain4j 框架在大模型应用开发中的核心实践。所有代码示例均来自项目实际代码。
