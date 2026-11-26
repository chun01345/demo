package com.example.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一响应体：{@code code} 业务状态码 / {@code msg} 提示信息 / {@code data} 数据。
 */
public class Result<T> {

    @Schema(description = "业务状态码", example = "20014")
    private int code;

    @Schema(description = "提示信息", example = "查询成功")
    private String msg;

    @Schema(description = "数据")
    private T data;

    public Result() {
    }

    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 只有提示、没有数据的场景（增删改） */
    public Result(int code, String msg) {
        this(code, msg, null);
    }

    //实现成功类

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> ok(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    //实现失败类

    public static <T> Result<T> fail(String msg) {
        return new Result<>(500, msg, null);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

    //getter 和 setter

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }
}
