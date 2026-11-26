package com.example.demo.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 返回学生头像（流式输出，需要登录）。
 */
@RestController
public class StudentPhotoController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/studentPhoto")
    public void studentPhoto(HttpServletResponse response) throws IOException {
        // TODO 从 token 里取当前学生 id，再查库拿头像文件名
        String photo = "defaultPhoto.jpg";

        Path file = Paths.get(uploadDir, photo);
        if (!Files.exists(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "头像不存在");
            return;
        }

        String contentType = Files.probeContentType(file);
        response.setContentType(contentType != null ? contentType : "application/octet-stream");
        response.setContentLengthLong(Files.size(file));

        try (InputStream in = Files.newInputStream(file)) {
            in.transferTo(response.getOutputStream());
        }
    }
}
