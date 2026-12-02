package com.foodapp.controller;

import com.foodapp.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api")
public class UploadController {

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<?> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "请选择要上传的文件");
        }

        try {
            // 创建上传目录
            String dateDir = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            File uploadDir = new File(uploadPath + File.separator + dateDir);
            if (!uploadDir.exists()) {
                if (!uploadDir.mkdirs()) {
                    return Result.error(500, "创建上传目录失败");
                }
            }
            
            // 文件原始名称
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                originalFilename = "unknown";
            }
            
            // 文件扩展名
            String suffix = originalFilename.contains(".") ? 
                originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            
            // 生成唯一文件名
            String newFilename = UUID.randomUUID().toString() + suffix;
            
            // 完整的文件路径
            Path filePath = Paths.get(uploadDir.getPath(), newFilename);
            
            // 直接使用transferTo方法，避免使用Files.copy
            File destFile = filePath.toFile();
            file.transferTo(destFile);
            
            // 文件访问URL
            String url = "/uploads/" + dateDir + "/" + newFilename;
            
            // 打印完整的文件路径，便于调试
            System.out.println("文件保存路径: " + filePath);
            System.out.println("文件访问URL: " + url);
            
            // 返回结果
            Map<String, Object> data = new HashMap<>();
            data.put("url", url);
            data.put("filename", newFilename);
            data.put("fullPath", uploadPath + File.separator + dateDir + File.separator + newFilename);
            
            return Result.success("上传成功", data);
            
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error(500, "文件上传失败: " + e.getMessage());
        }
    }
} 