package com.ccyv1.ccy_ai.core.saver;

import cn.hutool.core.util.StrUtil;
import com.ccyv1.ccy_ai.ai.model.HtmlCodeResult;
import com.ccyv1.ccy_ai.ai.model.enums.CodeGenTypeEnum;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;

public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult> {

    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    protected void saveFiles(HtmlCodeResult result, String baseDirPath) {
        writeToFile(baseDirPath, "index.html", result.getHtmlCode());
    }

    @Override
    protected void validateInput(HtmlCodeResult result) {
        super.validateInput(result);
        if (StrUtil.isBlank(result.getHtmlCode())) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML代码内容不能为空");
        }
    }
}