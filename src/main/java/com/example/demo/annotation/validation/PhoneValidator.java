package com.example.demo.annotation.validation;

import com.example.demo.annotation.Phone;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PhoneValidator implements ConstraintValidator<Phone, String> {

    /** 11 位数字，以 13/14/15/17/18/19 开头 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[345789]\\d{9}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // 选填字段不传时有效，是否必填由 @NotBlank 控制
        }
        return !value.isBlank() && PHONE_PATTERN.matcher(value).matches();
    }
}
