package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.utils.FileUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件上传控制器
 * 处理文件上传请求，将文件保存到指定目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * 将文件保存到配置的上传目录，使用UUID重命名避免冲突
     * @param file 上传的文件
     * @return 文件的访问路径（如 /uploads/xxx.jpg）
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String filePath = FileUtil.upload(file, uploadPath);
            return Result.success("上传成功", filePath);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
