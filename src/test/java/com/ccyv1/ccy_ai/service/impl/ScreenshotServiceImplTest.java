package com.ccyv1.ccy_ai.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ccyv1.ccy_ai.service.ScreenshotService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
public class ScreenshotServiceImplTest {

    @Resource
    private ScreenshotService screenshotService;

    @Test
    void testGenerateAndUploadScreenshot() {
        String testUrl = "https://www.baidu.com";
        String resultUrl = screenshotService.generateAndUploadScreenshot(testUrl);

        log.info("截图上传结果URL: {}", resultUrl);
        Assertions.assertTrue(StrUtil.isNotBlank(resultUrl), "返回的URL不应为空");
        Assertions.assertTrue(resultUrl.startsWith("http"), "URL应以http或https开头");
        Assertions.assertTrue(resultUrl.contains(".jpg"), "URL应包含.jpg图片后缀");
    }
}
