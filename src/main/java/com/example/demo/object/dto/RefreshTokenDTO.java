package com.example.demo.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "刷新令牌入参")
public class RefreshTokenDTO {
    @NotBlank(message = "refreshToken 不能为空")
    private String refreshToken;

    @Override
    public String toString() {
        return "RefreshTokenDTO{" +
                "refreshToken='" + refreshToken + '\'' +
                '}';
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
    // getter/setter
}