package com.example.demo.exception;

/**
 * 参数校验 / 绑定错误，对应 HTTP 400。
 */
public class ParamException extends RuntimeException {

    private final Integer code;

    public ParamException(String message) {
        this(400, message);
    }

    public ParamException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}