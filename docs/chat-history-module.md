# ChatHistory 对话历史模块技术文档

## 1. 概述

ChatHistory 模块负责对话历史的持久化存储、查询和关联管理。核心能力：

- 对话消息持久化（用户消息 + AI 回复 + 错误记录）
- 应用级别数据隔离（每个应用的对话历史独立）
- 游标分页查询（最新 N 条 + 向前加载更多）
- 级联删除（删除应用时自动清理关联对话历史）
- 管理员全量查看（时间倒序分页）

## 2. 数据库表结构

表名：`chat_history`

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（雪花 ID） |
| message | text | 消息内容 |
| messageType | varchar(32) | 消息类型（user / ai） |
| appId | bigint | 所属应用 ID |
| userId | bigint | 发送用户 ID |
| createTime | datetime | 创建时间 |
| updateTime | datetime | 更新时间 |
| isDelete | tinyint | 逻辑删除（0=正常, 1=删除） |

索引：
- `idx_appId` — 按应用查询
- `idx_createTime` — 按时间排序
- `idx_appId_createTime` — 游标分页核心索引

## 3. 模块文件结构

```
model/
  entity/ChatHistory.java           # 实体类（雪花 ID）
  enums/MessageTypeEnum.java        # 消息类型枚举（USER / AI）
  dto/chat/
    ChatHistoryQueryRequest.java    # 分页查询请求 DTO

service/
  ChatHistoryService.java           # 服务接口
  impl/ChatHistoryServiceImpl.java  # 服务实现

controller/
  ChatHistoryController.java        # 控制器
  AppController.java                # 级联删除 + 消息持久化（修改）

resources/mapper/
  ChatHistoryMapper.xml             # MyBatis 映射文件（空，BaseMapper 自动生成 SQL）
```

## 4. 核心设计

### 4.1 雪花 ID

实体 ID 使用 `KeyType.Generator, value = KeyGenerators.snowFlakeId`，与 User、App 实体保持一致。优势：

- 分布式唯一，无需数据库序列
- 趋势递增，对索引友好
- MyBatis-Flex 自动在插入前生成

### 4.2 游标分页

对话历史查询采用**游标分页**（Cursor-based Pagination），而非传统 offset 分页：

- **首次加载**：按 `createTime` 降序取最新 N 条
- **向前加载更多**：取 `id < cursorId` 的前 N 条记录

优势：数据不重复、不遗漏，适合实时追加的聊天场景。

### 4.3 级联删除

删除应用时，通过 `QueryWrapper.create().eq("appId", id)` 定位并逻辑删除该应用下所有对话历史。在 `AppController` 的两个删除方法中实现。

### 4.4 消息持久化时机

在 `AppController.chatToGenCode()` 流式 SSE 接口中：

```
用户发送消息
    ↓ save(user message, type=user)
AI 流式返回代码
    ↓ StringBuilder 收集完整响应
    ├── doOnComplete → save(full response, type=ai)
    └── doOnError   → save("AI 回复失败：" + error, type=ai)
```

## 5. API 接口文档

### 5.1 首次加载对话历史

```
GET /api/chatHistory/latest?appId={appId}&limit=10
```

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| appId | Long | 是 | - | 应用 ID |
| limit | int | 否 | 10 | 返回条数（最大 50） |

权限：登录用户 + 仅应用创建者或管理员可查看

返回：`BaseResponse<List<ChatHistory>>`

### 5.2 向前加载更多历史

```
GET /api/chatHistory/before?appId={appId}&cursorId={cursorId}&limit=10
```

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| appId | Long | 是 | - | 应用 ID |
| cursorId | Long | 是 | - | 当前最早消息的 ID |
| limit | int | 否 | 10 | 返回条数（最大 50） |

权限：同 5.1

返回：`BaseResponse<List<ChatHistory>>`

### 5.3 管理员分页查询

```
POST /api/chatHistory/admin/list/page
```

请求体：`ChatHistoryQueryRequest`（继承 PageRequest）

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| appId | Long | 否 | 按应用过滤 |
| userId | Long | 否 | 按用户过滤 |
| messageType | String | 否 | 按类型过滤（user/ai） |
| pageNum | int | 否 | 页码（默认 1） |
| pageSize | int | 否 | 每页条数（默认 10） |
| sortField | String | 否 | 排序字段 |
| sortOrder | String | 否 | ascend / descend（默认 descend） |

权限：仅管理员 `@AuthCheck(mustRole = "admin")`

返回：`BaseResponse<Page<ChatHistory>>`

### 5.4 SSE 聊天接口（持久化增强）

```
GET /api/app/chat/gen/code?appId={appId}&message={message}
```

该接口已增强，自动在流式响应前后保存用户消息和 AI 回复。无需额外调用。

## 6. MessageTypeEnum 枚举

| 枚举值 | text | value | 用途 |
|--------|------|-------|------|
| USER | 用户 | user | 用户发送的消息 |
| AI | AI | ai | AI 回复的消息 / 错误记录 |

## 7. 前端对接建议

### 首次进入应用页面

```javascript
// 1. 先加载历史消息
const history = await fetch(`/api/chatHistory/latest?appId=${appId}&limit=10`);

// 2. 有历史 → 直接展示；无历史 → 自动发送初始化提示词
if (history.length === 0) {
  sendInitPrompt();
}
displayMessages(history.reverse()); // 服务端返回倒序，前端需正序展示
```

### 向前加载更多

```javascript
const oldestId = messages[0].id; // 当前最早消息的 ID
const older = await fetch(`/api/chatHistory/before?appId=${appId}&cursorId=${oldestId}&limit=10`);
messages = [...older.reverse(), ...messages]; // 拼接到头部
```
