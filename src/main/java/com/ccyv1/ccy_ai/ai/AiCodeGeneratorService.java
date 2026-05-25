package com.ccyv1.ccy_ai.ai;

import com.ccyv1.ccy_ai.ai.model.HtmlCodeResult;
import com.ccyv1.ccy_ai.ai.model.MultiFileCodeResult;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 * AI 代码生成服务接口
 * <p>
 * 使用 LangChain4j 框架与 AI 模型交互，提供流式代码生成功能。
 * 通过 @SystemMessage 注解加载系统提示词模板，定义 AI 的行为规范。
 * </p>
 *
 * @author ccyv1
 */
public interface AiCodeGeneratorService {

    /**
     * 流式生成 HTML 代码
     * <p>
     * 根据用户消息，使用 AI 模型生成前端 HTML 页面代码。
     * 返回 Flux 响应式流，支持实时获取生成的代码片段。
     * </p>
     *
     * @param userMessage 用户的代码生成需求描述
     * @return 流式的 HTML 代码片段
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    Flux<String> generateHtmlCodeStream(String userMessage);

    /**
     * 流式生成多文件项目代码
     * <p>
     * 根据用户消息，使用 AI 模型生成包含多个文件的完整项目代码（如 Java 后端项目）。
     * 返回 Flux 响应式流，支持实时获取生成的代码片段。
     * </p>
     *
     * @param userMessage 用户的代码生成需求描述
     * @return 流式的项目代码片段
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    Flux<String> generateMultiFileCodeStream(String userMessage);

    /**
     * 生成 HTML 代码
     *
     * @param userMessage 用户提示词
     * @return AI 的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(String userMessage);

    /**
     * 生成多文件代码
     *
     * @param userMessage 用户提示词
     * @return AI 的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    MultiFileCodeResult generateMultiFileCode(String userMessage);

    /**
     * 生成 Vue 项目代码（流式）
     *
     * @param userMessage 用户提示词
     * @return AI 的输出结果
     */
    @SystemMessage(fromResource = "prompt/codegen-vue-project-system-prompt.txt")
    TokenStream generateVueProjectCodeStream(@MemoryId long appId, @UserMessage String userMessage);

    // ==================== 多模态方法 ====================

    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    Flux<String> generateHtmlCodeStream(@UserMessage dev.langchain4j.data.message.UserMessage userMessage);

    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    Flux<String> generateMultiFileCodeStream(@UserMessage dev.langchain4j.data.message.UserMessage userMessage);

    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(@UserMessage dev.langchain4j.data.message.UserMessage userMessage);

    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    MultiFileCodeResult generateMultiFileCode(@UserMessage dev.langchain4j.data.message.UserMessage userMessage);
}