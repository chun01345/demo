package com.example.demo.object.dto.login;

import com.example.demo.object.dto.student.StudentSaveDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 注册入参：同时创建“学生 + 账号”。
 * 学生字段和校验复用 {@link StudentSaveDTO}，这里只多一个密码；登录名固定用学号。
 */
@Getter
@Setter
@Schema(description = "注册入参")
public class RegisterDTO extends StudentSaveDTO {

    @Schema(description = "登录密码", example = "123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在 6~20 位之间")
    private String password;
}
