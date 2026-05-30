package com.tjun.controller;

import com.tjun.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${app.upload-path:./uploads}")
    private String uploadPath;

    /** 通用图片上传，返回访问路径 */
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String ext = ".png";
            String original = file.getOriginalFilename();
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf("."));
            }
            String filename = "img_" + UUID.randomUUID().toString().substring(0, 8) + "_" + System.currentTimeMillis() + ext;
            File dir = new File(uploadPath, "images");
            if (!dir.exists()) dir.mkdirs();
            File dest = new File(dir, filename);
            try (FileOutputStream fos = new FileOutputStream(dest)) {
                fos.write(file.getBytes());
            }
            return Result.ok("/uploads/images/" + filename);
        } catch (IOException e) {
            throw new RuntimeException("上传图片失败", e);
        }
    }
}
