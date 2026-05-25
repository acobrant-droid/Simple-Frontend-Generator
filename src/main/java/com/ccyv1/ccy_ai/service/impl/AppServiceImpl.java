package com.ccyv1.ccy_ai.service.impl;

// Hutool 工具类库导入
import cn.hutool.core.bean.BeanUtil;      // Bean 属性复制工具
import cn.hutool.core.collection.CollUtil; // 集合操作工具
import cn.hutool.core.io.FileUtil;         // 文件操作工具
import cn.hutool.core.util.RandomUtil;      // 随机数工具
import cn.hutool.core.util.StrUtil;        // 字符串操作工具
import cn.hutool.json.JSONUtil;

// MyBatis-Flex ORM 框架导入
import com.mybatisflex.core.query.QueryWrapper;           // 查询条件构造器
import com.mybatisflex.spring.service.impl.ServiceImpl;   // Service 基类实现

// 项目内部模块导入
import com.ccyv1.ccy_ai.ai.AiCodeGenTypeRoutingService;
import com.ccyv1.ccy_ai.ai.model.enums.CodeGenTypeEnum;         // 代码生成类型枚举
import com.ccyv1.ccy_ai.ai.model.message.AiResponseMessage;
import com.ccyv1.ccy_ai.constant.AppConstant;                     // 应用常量
import com.ccyv1.ccy_ai.core.AiCodeGeneratorFacade;             // AI 代码生成门面类（核心业务逻辑）
import com.ccyv1.ccy_ai.core.builder.VueProjectBuilder;          // Vue 项目构建器
import com.ccyv1.ccy_ai.core.ImageCollectionExecutor;            // 图片采集增强执行器
import com.ccyv1.ccy_ai.core.handler.StreamHandlerExecutor;      // 流处理器执行器
import com.ccyv1.ccy_ai.exception.BusinessException;            // 业务异常类
import com.ccyv1.ccy_ai.exception.ErrorCode;                    // 错误码枚举
import com.ccyv1.ccy_ai.exception.ThrowUtils;                   // 异常抛出工具类
import com.ccyv1.ccy_ai.model.dto.app.AppQueryRequest;          // 应用查询请求 DTO
import com.ccyv1.ccy_ai.model.dto.app.AppAddRequest;             // 应用创建请求 DTO
import com.ccyv1.ccy_ai.model.entity.App;                       // 应用实体类
import com.ccyv1.ccy_ai.model.entity.User;                      // 用户实体类
import com.ccyv1.ccy_ai.model.enums.ChatHistoryMessageTypeEnum;            // 消息类型枚举（USER/AI）
import com.ccyv1.ccy_ai.mapper.AppMapper;                       // 应用 Mapper 接口
import com.ccyv1.ccy_ai.model.vo.AppVO;                         // 应用视图对象
import com.ccyv1.ccy_ai.model.vo.UserVO;                        // 用户视图对象
import com.ccyv1.ccy_ai.service.AppService;                     // 应用服务接口
import com.ccyv1.ccy_ai.service.ChatHistoryService;             // 对话历史服务接口
import com.ccyv1.ccy_ai.service.ScreenshotService;              // 截图服务接口
import com.ccyv1.ccy_ai.service.UserService;                    // 用户服务接口

// Spring 框架导入
import jakarta.annotation.Resource;  // 依赖注入注解（Java EE 标准）
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;  // 服务层组件标识

// 响应式编程导入
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import reactor.core.publisher.Flux;  // Reactor 响应式流（用于流式数据输出）

// Java 标准库导入
import java.io.File;                        // 文件操作
import java.time.LocalDateTime;             // 时间日期
import java.util.ArrayList;              // ArrayList 集合实现
import java.util.List;                   // List 接口
import java.util.Map;                    // Map 接口
import java.util.Set;                    // Set 接口
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;      // Stream 流收集器

/**
 * 应用服务实现类
 * 继承 ServiceImpl 获得基础 CRUD 能力，实现 AppService 接口提供业务方法
 *
 * @author 陈曹宇
 */
@Service  // Spring 服务层注解，标记为 Bean 并自动注册到容器
@Slf4j
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {

    // ==================== 依赖注入 ====================
    
    /**
     * 注入用户服务
     * @Resource 是 Java EE 标准的依赖注入注解，按名称匹配
     */
    @Resource
    private UserService userService;

    /**
     * 注入对话历史服务
     * 用于保存和管理用户的对话记录
     */
    @Resource
    private ChatHistoryService chatHistoryService;

    /**
     * 注入 AI 代码生成门面类
     * 封装了与 AI 模型交互的复杂逻辑，提供简化的调用接口
     */
    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Resource
    private StreamHandlerExecutor streamHandlerExecutor;

    @Resource
    private VueProjectBuilder vueProjectBuilder;

    @Resource
    private ScreenshotService screenshotService;

    @Resource
    private AiCodeGenTypeRoutingService aiCodeGenTypeRoutingService;

    @Resource
    private ImageCollectionExecutor imageCollectionExecutor;

    @Value("${code.deploy-host:http://localhost}")
    private String deployHost;

    /**
     * 将 App 实体转换为 AppVO 视图对象
     * VO（View Object）用于前端展示，可以隐藏敏感字段或关联其他数据
     *
     * @param app 应用实体对象
     * @return 应用视图对象，包含用户信息
     */
    @Override
    public AppVO getAppVO(App app) {
        // 空值保护：如果传入 null，直接返回 null
        if (app == null) {
            return null;
        }
        
        // 创建 VO 对象
        AppVO appVO = new AppVO();
        
        // BeanUtil.copyProperties: Hutool 工具方法，将 app 的属性复制到 appVO
        // 要求两个对象的字段名和类型一致，底层使用反射实现
        BeanUtil.copyProperties(app, appVO);
        
        // 获取关联的用户 ID
        Long userId = app.getUserId();
        
        // 如果用户 ID 不为空，则查询用户信息并设置到 VO 中
        if (userId != null) {
            // 根据用户 ID 从数据库查询用户实体
            User user = userService.getById(userId);
            
            // 将用户实体转换为用户 VO（脱敏处理，移除密码等敏感信息）
            UserVO userVO = userService.getUserVO(user);
            
            // 将用户 VO 设置到应用 VO 中，形成嵌套结构
            appVO.setUser(userVO);
        }
        
        // 返回完整的应用视图对象
        return appVO;
    }

    /**
     * 批量将 App 实体列表转换为 AppVO 列表
     * 使用批量查询优化性能，避免 N+1 查询问题
     *
     * @param appList 应用实体列表
     * @return 应用视图对象列表
     */
    @Override
    public List<AppVO> getAppVOList(List<App> appList) {
        // CollUtil.isEmpty: Hutool 工具方法，同时检查 null 和空集合
        if (CollUtil.isEmpty(appList)) {
            // 返回空列表而非 null，避免调用方出现 NullPointerException
            return new ArrayList<>();
        }
        
        // 第一步：提取所有用户 ID，去重后放入 Set 集合
        // stream(): 将 List 转换为流式处理
        // map(App::getUserId): 方法引用，对每个 App 对象调用 getUserId() 方法
        // collect(Collectors.toSet()): 收集结果到 Set 集合（自动去重）
        Set<Long> userIds = appList.stream()
                .map(App::getUserId)
                .collect(Collectors.toSet());
        
        // 第二步：批量查询用户信息并转换为 VO
        // listByIds(userIds): 一次性查询所有用户，避免循环查询数据库
        // stream(): 将用户列表转为流
        // collect(Collectors.toMap(...)): 收集为 Map<用户ID, 用户VO>
        //   - User::getId: 键提取器，使用用户 ID 作为 Map 的 key
        //   - userService::getUserVO: 值提取器，将每个 User 转换为 UserVO
        Map<Long, UserVO> userVOMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVO));
        
        // 第三步：将 App 列表转换为 AppVO 列表
        return appList.stream().map(app -> {
            // 创建 AppVO 对象
            AppVO appVO = new AppVO();
            
            // 复制 App 的基础属性到 AppVO
            BeanUtil.copyProperties(app, appVO);
            
            // 从预加载的 Map 中获取用户 VO（O(1) 时间复杂度）
            UserVO userVO = userVOMap.get(app.getUserId());
            
            // 设置用户信息
            appVO.setUser(userVO);
            
            // 返回转换后的 AppVO
            return appVO;
        }).collect(Collectors.toList());  // 收集结果为 List
    }

    /**
     * 根据查询请求构建动态查询条件
     * 使用 QueryWrapper 实现灵活的多条件组合查询
     *
     * @param appQueryRequest 查询请求参数对象
     * @return 查询条件包装器
     */
    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        // 参数校验：如果请求对象为 null，抛出参数错误异常
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        
        // 从请求对象中提取各个查询字段
        Long id = appQueryRequest.getId();                // 应用 ID（精确匹配）
        String appName = appQueryRequest.getAppName();    // 应用名称（模糊匹配）
        String codeGenType = appQueryRequest.getCodeGenType();  // 代码生成类型（精确匹配）
        String deployKey = appQueryRequest.getDeployKey();      // 部署密钥（精确匹配）
        Long userId = appQueryRequest.getUserId();        // 用户 ID（精确匹配）
        Integer priority = appQueryRequest.getPriority(); // 优先级（精确匹配）
        String sortField = appQueryRequest.getSortField();    // 排序字段
        String sortOrder = appQueryRequest.getSortOrder();    // 排序方向（ascend/descend）
        
        // 构建查询条件
        return QueryWrapper.create()  // 创建查询包装器实例
                .eq("id", id)                    // 等于条件：id = ?
                .eq("codeGenType", codeGenType)  // 等于条件：code_gen_type = ?
                .eq("deployKey", deployKey)      // 等于条件：deploy_key = ?
                .eq("userId", userId)            // 等于条件：user_id = ?
                .eq("priority", priority)        // 等于条件：priority = ?
                .like("appName", appName)        // 模糊查询：app_name LIKE %?%
                .orderBy(sortField, "ascend".equals(sortOrder));  // 动态排序：如果 sortOrder 为 "ascend" 则升序，否则降序
    }

    /**
     * 流式对话生成代码（核心业务方法）
     * 结合 AI 模型实时生成代码，并通过响应式流返回结果
     * 同时自动保存对话历史到数据库
     *
     * @param appId     应用 ID，用于确定代码生成上下文
     * @param message   用户输入的提示词或需求描述
     * @param loginUser 当前登录用户，用于权限校验和记录归属
     * @return Flux<String> 响应式流，逐块返回生成的代码片段
     */
    @Override
    public Flux<String> chatToGenCode(Long appId, String message, User loginUser) {
        // ==================== 参数校验 ====================
        
        // ThrowUtils.throwIf: 工具方法，如果第一个参数为 true 则抛出异常
        // 校验应用 ID 不能为空且必须大于 0
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        
        // StrUtil.isBlank: Hutool 工具方法，检查字符串是否为 null、空串或纯空白字符
        // 校验用户消息不能为空
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
        
        // ==================== 权限校验 ====================
        
        // 根据应用 ID 查询应用信息
        App app = this.getById(appId);
        
        // 校验应用是否存在
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        
        // 校验当前用户是否有权限访问该应用（只有创建者才能使用）
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限访问该应用");
        }
        
        // ==================== 业务逻辑处理 ====================
        
        // 获取应用的代码生成类型（如：MULTI_FILE、SINGLE_FILE 等）
        String codeGenTypeStr = app.getCodeGenType();
        
        // 将字符串类型的枚举值转换为枚举对象
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenTypeStr);
        
        // 校验代码生成类型是否合法
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型");
        }
        
        // ==================== 保存用户消息到对话历史 ====================
        
        // 调用对话历史服务保存用户发送的消息
        // saveMessage 是自定义方法，内部会创建 ChatHistory 实体并保存到数据库
        chatHistoryService.saveMessage(appId, loginUser.getId(), message, ChatHistoryMessageTypeEnum.USER.getValue());
        
        // ==================== 编辑请求检测：Vue项目强制工具链模式 ====================
        
        // 如果消息中包含选中元素信息，说明是可视化编辑请求，追加工具链强制指令
        if (message.contains("选中元素信息") && codeGenTypeEnum == CodeGenTypeEnum.VUE_PROJECT) {
            message = "【重要：这是一次编辑修改请求，你必须通过工具链完成，严禁直接输出代码！】\n" + message;
        }
        
        // ==================== 调用 AI 生成代码流 ====================
        
        // 通过门面类调用 AI 服务，生成代码的响应式流
        // generateAndSaveCodeStream 返回 Flux<String>，会逐步 emit 代码片段
        Flux<String> codeStream;
        // 多模态支持：检测消息中的 [图片]URL
        Pattern imagePattern = Pattern.compile("\\[图片\\](https?://[^\\s]+)");
        Matcher imageMatcher = imagePattern.matcher(message);
        if (imageMatcher.find()) {
            String imageUrl = imageMatcher.group(1);
            String textContent = imageMatcher.replaceAll("").trim();
            var result = imageCollectionExecutor.collectAndEnhanceWithPlan(textContent);
            Flux<String> statusFlux = wrapStatusFlux(result.statusStream(), codeGenTypeEnum);
            codeStream = statusFlux.concatWith(
                    result.enhancedMono().flatMapMany(enhancedText -> {
                        UserMessage userMsg = UserMessage.from(
                                TextContent.from(enhancedText),
                                ImageContent.from(imageUrl)
                        );
                        return aiCodeGeneratorFacade.generateAndSaveCodeStream(userMsg, codeGenTypeEnum, appId);
                    }));
            log.info("多模态消息处理: 图片URL={}", imageUrl);
        } else {
            var result = imageCollectionExecutor.collectAndEnhanceWithPlan(message);
            Flux<String> statusFlux = wrapStatusFlux(result.statusStream(), codeGenTypeEnum);
            codeStream = statusFlux.concatWith(
                    result.enhancedMono().flatMapMany(enhancedMessage ->
                            aiCodeGeneratorFacade.generateAndSaveCodeStream(enhancedMessage, codeGenTypeEnum, appId)));
        }
        
        // ==================== 流式处理与对话历史保存 ====================
        
        // 使用流处理器执行器自动处理不同类型的数据，并在完成后保存对话历史
        return streamHandlerExecutor.doExecute(codeStream, chatHistoryService, appId, loginUser, codeGenTypeEnum);
    }

    @Override
    public String deployApp(Long appId, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 错误");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");
        // 2. 查询应用信息
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        // 3. 权限校验，仅本人可以部署自己的应用
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限部署该应用");
        }
        // 4. 检查是否已有 deployKey
        String deployKey = app.getDeployKey();
        // 如果没有，则生成 6 位 deployKey（字母 + 数字）
        if (StrUtil.isBlank(deployKey)) {
            deployKey = RandomUtil.randomString(6);
        }
        // 5. 获取代码生成类型，获取原始代码生成路径（应用访问目录）
        String codeGenType = app.getCodeGenType();
        String sourceDirName = codeGenType + "_" + appId;
        String sourceDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + sourceDirName;
        // 6. 检查源目录是否存在
        File sourceDir = new File(sourceDirPath);
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "应用代码不存在，请先生成代码");
        }
        // 7. Vue 项目特殊处理：执行构建
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenType);
        if (codeGenTypeEnum == CodeGenTypeEnum.VUE_PROJECT) {
            // Vue 项目需要构建
            boolean buildSuccess = vueProjectBuilder.buildProject(sourceDirPath);
            ThrowUtils.throwIf(!buildSuccess, ErrorCode.SYSTEM_ERROR, "Vue 项目构建失败，请检查代码和依赖");
            // 检查 dist 目录是否存在
            File distDir = new File(sourceDirPath, "dist");
            ThrowUtils.throwIf(!distDir.exists(), ErrorCode.SYSTEM_ERROR, "Vue 项目构建完成但未生成 dist 目录");
            // 将 dist 目录作为部署源
            sourceDir = distDir;
            log.info("Vue 项目构建成功，将部署 dist 目录: {}", distDir.getAbsolutePath());
        }
        // 8. 复制文件到部署目录
        String deployDirPath = AppConstant.CODE_DEPLOY_ROOT_DIR + File.separator + deployKey;
        try {
            FileUtil.copyContent(sourceDir, new File(deployDirPath), true);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "应用部署失败：" + e.getMessage());
        }
        // 9. 更新数据库
        App updateApp = new App();
        updateApp.setId(appId);
        updateApp.setDeployKey(deployKey);
        updateApp.setDeployedTime(LocalDateTime.now());
        boolean updateResult = this.updateById(updateApp);
        ThrowUtils.throwIf(!updateResult, ErrorCode.OPERATION_ERROR, "更新应用部署信息失败");
        // 10. 构建应用访问 URL
        String appDeployUrl = String.format("%s/api/static/deploy/%s/", deployHost, deployKey);
        // 11. 异步生成截图并更新应用封面
        generateAppScreenshotAsync(appId, appDeployUrl);
        return appDeployUrl;
    }

    @Override
    public void generateAppScreenshotAsync(Long appId, String appUrl) {
        Thread.startVirtualThread(() -> {
            String screenshotUrl = screenshotService.generateAndUploadScreenshot(appUrl);
            App updateApp = new App();
            updateApp.setId(appId);
            updateApp.setCover(screenshotUrl);
            boolean updated = this.updateById(updateApp);
            ThrowUtils.throwIf(!updated, ErrorCode.OPERATION_ERROR, "更新应用封面字段失败");
        });
    }

    @Override
    public Long createApp(AppAddRequest appAddRequest, User loginUser) {
        String initPrompt = appAddRequest.getInitPrompt();
        ThrowUtils.throwIf(StrUtil.isBlank(initPrompt), ErrorCode.PARAMS_ERROR, "初始化 prompt 不能为空");
        App app = new App();
        BeanUtil.copyProperties(appAddRequest, app);
        app.setUserId(loginUser.getId());
        app.setAppName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)));
        // 使用 AI 智能选择代码生成类型
        CodeGenTypeEnum selectedCodeGenType = aiCodeGenTypeRoutingService.routeCodeGenType(initPrompt);
        app.setCodeGenType(selectedCodeGenType.getValue());
        boolean result = this.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        log.info("应用创建成功，ID: {}, 类型: {}", app.getId(), selectedCodeGenType.getValue());
        return app.getId();
    }

    @Override
    public String rebuildApp(Long appId, User loginUser) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 错误");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");
        App app = this.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");
        if (!app.getUserId().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限操作该应用");
        }
        CodeGenTypeEnum codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(app.getCodeGenType());
        ThrowUtils.throwIf(codeGenTypeEnum != CodeGenTypeEnum.VUE_PROJECT, ErrorCode.PARAMS_ERROR, "仅支持 Vue 工程重新构建");
        String sourceDirName = "vue_project_" + appId;
        String sourceDirPath = AppConstant.CODE_OUTPUT_ROOT_DIR + File.separator + sourceDirName;
        File sourceDir = new File(sourceDirPath);
        ThrowUtils.throwIf(!sourceDir.exists() || !sourceDir.isDirectory(), ErrorCode.NOT_FOUND_ERROR, "项目目录不存在");
        log.info("开始重新构建 Vue 项目预览: {}", sourceDirPath);
        boolean buildSuccess = vueProjectBuilder.buildProject(sourceDirPath);
        ThrowUtils.throwIf(!buildSuccess, ErrorCode.SYSTEM_ERROR, "Vue 项目构建失败");
        File distDir = new File(sourceDirPath, "dist");
        ThrowUtils.throwIf(!distDir.exists(), ErrorCode.SYSTEM_ERROR, "构建完成但未生成 dist 目录");
        log.info("Vue 项目重新构建成功: {}", sourceDirPath);
        return "构建成功";
    }

    private Flux<String> wrapStatusFlux(Flux<String> statusStream, CodeGenTypeEnum codeGenTypeEnum) {
        if (codeGenTypeEnum == CodeGenTypeEnum.VUE_PROJECT) {
            return statusStream.map(text -> JSONUtil.toJsonStr(new AiResponseMessage(text)));
        }
        return statusStream;
    }
}
