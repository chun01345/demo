package com.example.demo.service.impl;

import com.example.demo.common.Code;
import com.example.demo.common.Result;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.SystemException;
import com.example.demo.service.UploadPhotoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;


/*@Service
public class UploadPhotoServiceImpl implements UploadPhotoService {
    @Override
    public Result<String> uploadPhoto(MultipartFile file){
        Integer code = 200;
        String mes = "success";
        String data = null;
        //文件是否为空
        if (file.isEmpty()) {
            code = 500;
            mes = "file is empty";
        }else {
            //获取文件名(上传文件的原始名字)
            String originalFilename = file.getOriginalFilename();
            //获取文件的后缀
            String fileSuffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            //构造新的文件名字（保存到服务器使用的文件名）
            String fileName = UUID.randomUUID().toString() + fileSuffix;

            //TODO:实现异常处理
            if (file == null || file.isEmpty()) {
                throw new BusinessException(Code.SAVE_ERR, "文件不能为空");
            }
            if (file.getSize() > 5 * 1024 * 1024) {
                throw new BusinessException(Code.SAVE_ERR, "文件不能超过 5MB");
            }
            //构造文件保存路径
            String savePath = ResourceUtils.getURL("upload").getPath();
            savePath =savePath+ File.separator+ fileName;
            //上传文件
            file.transferTo(new File(savePath));

        }
        return new Result(code, mes, data);
    }*/

@Service
public class UploadPhotoServiceImpl implements UploadPhotoService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String uploadPhoto(MultipartFile file) {
        // 1. 先判 null，再判 empty（顺序不能反）
        if (file == null || file.isEmpty()) {
            throw new BusinessException(Code.SAVE_ERR, "文件不能为空");
        }
        // 2. 大小
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException(Code.SAVE_ERR, "文件不能超过 5MB");
        }
        // 3. 文件名与后缀
        String original = file.getOriginalFilename();
        if (original == null || !original.contains(".")) {
            throw new BusinessException(Code.SAVE_ERR, "文件名不合法");
        }
        String suffix = original.substring(original.lastIndexOf('.')).toLowerCase();
        if (!Set.of(".jpg", ".jpeg", ".png", ".gif").contains(suffix)) {
            throw new BusinessException(Code.SAVE_ERR, "只支持 jpg/jpeg/png/gif");
        }

        // 4. 落盘：IO 异常包装成系统异常，不要让 IOException 直接冒出去
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(fileName).toFile());
        } catch (IOException e) {
            throw new SystemException(Code.SYSTEM_ERR, "文件保存失败", e);
        }

        return "/uploads/" + fileName;   // 返回相对路径或完整 URL
    }
}
