package com.ccyv1.ccy_ai.manager;

import cn.hutool.core.io.FileUtil;
import com.ccyv1.ccy_ai.config.CosClientConfig;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.nio.charset.StandardCharsets;

@Slf4j
@SpringBootTest
public class CosManagerTest {

    @Resource
    private CosManager cosManager;

    @Test
    void testUploadFile() {
        // 创建临时测试文件
        String testFilePath = System.getProperty("user.dir") + File.separator + "tmp" + File.separator + "cos_test.txt";
        FileUtil.mkdir(new File(testFilePath).getParent());
        FileUtil.writeString("COS upload test - " + System.currentTimeMillis(), testFilePath, StandardCharsets.UTF_8);

        File testFile = new File(testFilePath);
        Assertions.assertTrue(testFile.exists(), "测试文件创建失败");

        try {
            // 上传到 COS
            String key = "/test/" + System.currentTimeMillis() + ".txt";
            String url = cosManager.uploadFile(key, testFile);

            log.info("COS上传结果: {}", url);
            Assertions.assertNotNull(url, "上传返回的URL不应为空");
            Assertions.assertTrue(url.startsWith("http"), "URL应以http开头");
        } finally {
            // 清理本地测试文件
            FileUtil.del(testFilePath);
        }
    }
}
