package com.example.demo.object.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "登录入参")
public class LoginDTO {

    @Schema(description = "用户姓名", example = "张三")
    @NotBlank(message = "用户名不能为空")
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
