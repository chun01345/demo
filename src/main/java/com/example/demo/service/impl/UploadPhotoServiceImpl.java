package com.example.demo.service.impl;

import com.example.demo.common.Code;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.SystemException;
import com.example.demo.service.UploadPhotoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传：校验（非空 / 大小 / 后缀白名单）→ UUID 重命名落盘 → 返回可访问的相对路径。
 */
@Service
public class UploadPhotoServiceImpl implements UploadPhotoService {

    private static final Logger log = LoggerFactory.getLogger(UploadPhotoServiceImpl.class);

    /** 允许的图片后缀，其余一律拒绝 */
    private static final Set<String> ALLOWED_SUFFIX = Set.of(".jpg", ".jpeg", ".png", ".gif");

    /** 单文件上限，与 spring.servlet.multipart.max-file-size 保持一致 */
    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String uploadPhoto(MultipartFile file) {
        // 1. 先判 null，再判 empty（顺序不能反）
        if (file == null || file.isEmpty()) {
            throw new BusinessException(Code.SAVE_ERR, "文件不能为空");
        }
        // 2. 大小
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException(Code.SAVE_ERR, "文件不能超过 5MB");
        }
        // 3. 文件名与后缀白名单
        String original = file.getOriginalFilename();
        if (original == null || !original.contains(".")) {
            throw new BusinessException(Code.SAVE_ERR, "文件名不合法");
        }
        String suffix = original.substring(original.lastIndexOf('.')).toLowerCase();
        if (!ALLOWED_SUFFIX.contains(suffix)) {
            throw new BusinessException(Code.SAVE_ERR, "只支持 jpg/jpeg/png/gif");
        }

        // 4. 落盘：UUID 重命名，既不覆盖旧文件，也不受原始文件名里的路径影响
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 必须转绝对路径：Servlet 的 transferTo 会把相对路径解析到临时目录，而不是项目根目录
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(fileName).toFile());
        } catch (IOException e) {
            log.error("文件保存失败 dir={}", dir, e);
            throw new SystemException(Code.SYSTEM_ERR, "文件保存失败", e);
        }

        // 5. 返回静态映射路径，由 WebConfig 的 /uploads/** 对外提供访问
        return "/uploads/" + fileName;
    }
}
