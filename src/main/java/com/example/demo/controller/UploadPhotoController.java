package com.example.demo.controller;

import com.example.demo.annotation.Role;
import com.example.demo.common.Result;
import com.example.demo.service.UploadPhotoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * 图片上传：文件落到本地磁盘，返回可直接访问的完整 URL。
 */
@Tag(name = "文件上传", description = "图片上传与返回访问地址")
@Slf4j
@Role("STUDENT")
@RestController
@RequiredArgsConstructor
public class UploadPhotoController {

    private final UploadPhotoService uploadPhotoService;

    @Operation(summary = "上传图片",
            description = "表单字段名必须是 file；支持 jpg/jpeg/png/gif，单文件不超过 5MB；返回可直接访问的完整 URL")
    @PostMapping(value = "/uploadPhoto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadPhoto(
            @Parameter(description = "图片文件，表单字段名 file") @RequestParam("file") MultipartFile file) {
        String path = uploadPhotoService.uploadPhoto(file);
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(path)
                .toUriString();
        log.info("文件上传成功 url={}", url);
        return Result.ok("上传成功", url);
    }
}
