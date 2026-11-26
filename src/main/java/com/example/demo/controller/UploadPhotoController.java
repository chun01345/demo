package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.service.UploadPhotoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Slf4j
public class UploadPhotoController {

    @Autowired
    private UploadPhotoService uploadPhotoService;

    @PostMapping("/uploadPhoto")
    public Result<String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        String path = uploadPhotoService.uploadPhoto(file);
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path)
                .toUriString();
        log.info("文件上传成功 url={}", url);
        return Result.ok("上传成功", url);
    }
}
