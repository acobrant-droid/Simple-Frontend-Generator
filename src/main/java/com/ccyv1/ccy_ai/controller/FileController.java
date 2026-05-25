package com.ccyv1.ccy_ai.controller;

import com.ccyv1.ccy_ai.common.BaseResponse;
import com.ccyv1.ccy_ai.common.ResultUtils;
import com.ccyv1.ccy_ai.exception.BusinessException;
import com.ccyv1.ccy_ai.exception.ErrorCode;
import com.ccyv1.ccy_ai.manager.CosManager;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private CosManager cosManager;

    private static final long MAX_SIZE = 30 * 1024 * 1024; // 30MB

    @PostMapping("/upload")
    public BaseResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件大小不能超过10MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "仅支持上传图片文件");
        }
        try {
            // 生成临时本地文件
            File tempFile = File.createTempFile("upload_", getSuffix(file.getOriginalFilename()));
            file.transferTo(tempFile);
            // 上传到 COS
            String key = "/uploads/" + UUID.randomUUID().toString().substring(0, 8) + getSuffix(file.getOriginalFilename());
            String url = cosManager.uploadFile(key, tempFile);
            // 清理临时文件
            tempFile.delete();
            if (url == null) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传COS失败");
            }
            log.info("图片上传成功: {}", url);
            return ResultUtils.success(url);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传失败");
        }
    }

    private String getSuffix(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".png";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
}
