package com.example.demo.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务。
 */
public interface UploadPhotoService {

    /**
     * 保存上传的图片，返回可访问的相对路径（如 /uploads/xxx.png）。
     *
     * @param file 上传的图片文件
     * @return 静态资源相对路径
     */
    String uploadPhoto(MultipartFile file);
}
