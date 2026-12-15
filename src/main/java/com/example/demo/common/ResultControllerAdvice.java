package com.example.demo.common;


import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.SystemException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;


@RestControllerAdvice
public class ResultControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(ResultControllerAdvice.class);

    /** 业务异常 → 400 */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> business(BusinessException ex) {
        return Result.fail(ex.getCode(), ex.getMessage());
    }

    /** 请求体校验失败 → 400 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> bodyInvalid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst().map(FieldError::getDefaultMessage).orElse("参数校验失败");
        return Result.fail(400, msg);
    }

    /** 方法参数校验失败（@Phone 用在 @RequestParam 上）→ 400 */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> paramInvalid(ConstraintViolationException ex) {
        String msg = ex.getConstraintViolations().stream()
                .findFirst().map(ConstraintViolation::getMessage).orElse("参数校验失败");
        return Result.fail(400, msg);
    }

    /** 数据库异常 → 500 */

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> dataAccess(DataAccessException ex) {
        log.error("数据库异常: {}", ex.getMostSpecificCause().getMessage(), ex);
        return Result.fail(Code.SYSTEM_ERR, "数据库操作失败");
    }

    /** 系统异常 + 其他未预期异常 → 500 */
    @ExceptionHandler({SystemException.class, Exception.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> other(Exception ex) {
        if (ex instanceof SystemException se) {
            log.error("系统异常", se);
            return Result.fail(se.getCode(), se.getMessage());
        }
        log.error("未处理异常", ex);
        return Result.fail(Code.SYSTEM_ERR, "系统繁忙，请稍后再试");
    }

    //json写错
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> httpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("请求参数错误", ex);
        return Result.fail(400, "请求参数错误");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> typeMismatch(MethodArgumentTypeMismatchException ex) {
        return Result.fail(400, "参数 " + ex.getName() + " 格式不正确");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> notFound(NoResourceFoundException ex) {
        return Result.fail(404, "接口不存在");
    }

    /** 请求方法不支持 → 405 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> methodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("请求方法不支持 method={} supported={}", ex.getMethod(), ex.getSupportedHttpMethods());
        return Result.fail(405, "不支持的请求方法: " + ex.getMethod());
    }

    /** Content-Type 不支持 → 415 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<Void> mediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        return Result.fail(415, "不支持的 Content-Type: " + ex.getContentType());
    }

    // token 验签失败 / 类型不匹配（如用 access 换 token）
    @ExceptionHandler(JWTVerificationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> jwtInvalid(JWTVerificationException ex) {
        log.warn("token 校验失败: {}", ex.getMessage());
        return Result.fail(401, "token 无效");
    }




    // 文件超过 spring.servlet.multipart.max-file-size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> tooLarge(MaxUploadSizeExceededException ex) {
        log.warn("文件超过大小限制", ex);
        return Result.fail(400, "文件超过大小限制");
    }

    /** 表单里没有 file 字段（上传接口专用）→ 400 */
    @ExceptionHandler(MissingServletRequestPartException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> missingPart(MissingServletRequestPartException ex) {
        return Result.fail(400, "缺少文件参数 " + ex.getRequestPartName());
    }

    /** 缺少 @RequestParam 参数 → 400 */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> missingParam(MissingServletRequestParameterException ex) {
        return Result.fail(400, "缺少参数 " + ex.getParameterName());
    }


    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> methodParamInvalid(HandlerMethodValidationException ex) {
        String msg = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream())
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse("参数校验失败");
        return Result.fail(400, msg);
    }
}
