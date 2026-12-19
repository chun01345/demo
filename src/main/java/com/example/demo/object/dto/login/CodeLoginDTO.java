package com.example.demo.object.dto.login;

import com.example.demo.annotation.Phone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CodeLoginDTO {
    @NotBlank(message = "手机号不能为空")
    @Phone
    private String phone;

    @NotBlank(message = "验证码不能为空")
    @Pattern(regexp = "\\d{6}", message = "验证码必须是 6 位数字")
    private String code;
}
