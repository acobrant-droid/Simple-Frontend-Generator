package com.ccyv1.ccy_ai.core.saver;

import cn.hutool.core.util.StrUtil;
import com.ccyv1.ccy_ai.ai.model.MultiFileCodeResult;
import com.ccyv1.ccy_ai.ai.model.enums.CodeGenTypeEnum;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;

public class MultiFileCodeFileSaverTemplate extends CodeFileSaverTemplate<MultiFileCodeResult> {

    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    protected void saveFiles(MultiFileCodeResult result, String baseDirPath) {
        writeToFile(baseDirPath, "index.html", result.getHtmlCode());
        writeToFile(baseDirPath, "style.css", result.getCssCode());
        writeToFile(baseDirPath, "script.js", result.getJsCode());
    }

    @Override
    protected void validateInput(MultiFileCodeResult result) {
        super.validateInput(result);
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码内容不能为空");
        }
    }
}