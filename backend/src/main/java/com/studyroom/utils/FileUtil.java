package com.studyroom.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传工具类
 * 处理文件上传、保存、删除等操作
 */
public class FileUtil {

    /**
     * 上传文件并返回文件访问路径
     * @param file 上传的文件对象
     * @param uploadPath 文件存储的物理路径
     * @return 文件的访问路径（如 /uploads/xxx.jpg）
     * @throws IOException 文件操作异常
     */
    public static String upload(MultipartFile file, String uploadPath) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件不能为空");
        }

        /* 确保上传目录存在 */
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        /* 获取文件原始名称和后缀 */
        String originalFilename = file.getOriginalFilename();
        String suffix = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        /* 使用UUID生成唯一文件名，避免文件名冲突 */
        String newFileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        /* 将文件保存到目标路径 */
        File destFile = new File(uploadPath + newFileName);
        file.transferTo(destFile);

        /* 返回文件访问路径 */
        return "/uploads/" + newFileName;
    }

    /**
     * 删除文件
     * @param filePath 文件的访问路径
     * @param uploadPath 文件存储的物理路径
     * @return 删除是否成功
     */
    public static boolean delete(String filePath, String uploadPath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        /* 从访问路径中提取文件名 */
        String fileName = filePath.replace("/uploads/", "");
        File file = new File(uploadPath + fileName);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }
}
