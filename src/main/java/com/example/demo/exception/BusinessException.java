package com.example.demo.exception;

import com.example.demo.common.Code;

public class BusinessException extends RuntimeException{
    private Integer code;

    public Integer getCode() {
        return code;
    }

    public BusinessException(Integer code, String message ) {
        super(message);
        this.code = code;
    }

    public BusinessException(Integer code,String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /** 参数 / 业务校验失败（HTTP 400） */
    public static BusinessException param(String message) {
        return new BusinessException(Code.PARAM_ERR, message);
    }
}
