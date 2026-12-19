package com.example.demo.object.dto.login;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "刷新令牌入参")
public class RefreshTokenDTO {
    @NotBlank(message = "refreshToken 不能为空")
    private String refreshToken;
}
