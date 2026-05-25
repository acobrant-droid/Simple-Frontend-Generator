package com.ccyv1.ccy_ai.core.parser;

import com.ccyv1.ccy_ai.ai.model.enums.CodeGenTypeEnum;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;

public class CodeParserExecutor {

    private static final HtmlCodeParser htmlCodeParser = new HtmlCodeParser();

    private static final MultiFileCodeParser multiFileCodeParser = new MultiFileCodeParser();

    public static Object executeParser(String codeContent, CodeGenTypeEnum codeGenType) {
        return switch (codeGenType) {
            case HTML -> htmlCodeParser.parseCode(codeContent);
            case MULTI_FILE -> multiFileCodeParser.parseCode(codeContent);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型: " + codeGenType);
        };
    }
}
