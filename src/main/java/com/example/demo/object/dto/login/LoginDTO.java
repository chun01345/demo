package com.example.demo.object.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "登录入参")
public class LoginDTO {

    @Schema(description = "登录名（学号，如 2024001；管理员为 admin）", example = "2024001")
    @NotBlank(message = "登录名不能为空")
    private String userName;

    @Schema(description = "用户密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
