package com.example.demo.service;

import com.example.demo.common.Result;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UploadPhotoService {
    String uploadPhoto(MultipartFile file);
}
