package com.example.demo.common;


import com.example.demo.controller.Code;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.SystemException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ResultControllerAdvice {

    // 统一处理异常
    //@ExceptionHandler用于接受异常对象，进行处理
    @ExceptionHandler(SystemException.class)
    public Result doSystemException(SystemException ex) {
        //记录日志
        //发送消息给运维
        //发送邮件给开发人员，ex对象发送
        return Result.fail(ex.getCode(), ex.getMessage());
    }



    @ExceptionHandler(BusinessException.class)
    public Result doBusinessException(BusinessException ex) {
        return Result.fail(ex.getCode(), ex.getMessage());
    }
    // 统一处理其他异常
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception ex) {
        System.out.println("统一处理异常：" + ex.getMessage());
        return Result.fail(Code.UNKNOW_ERR, "系统繁忙，请稍后再试");

    }

    // phone处理参数校验失败异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result PhoneNotValid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("参数校验失败");
        return Result.fail(400, msg);
    }

    // 处理参数校验失败异常
    @ExceptionHandler(ConstraintViolationException.class)
    public Result handleConstraint(ConstraintViolationException ex) {
        String msg = ex.getConstraintViolations().stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse("参数校验失败");
        return Result.fail(400, msg);
    }
}




