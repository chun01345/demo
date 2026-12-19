package com.example.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 统一响应体：{@code code} 业务状态码 / {@code msg} 提示信息 / {@code data} 数据。
 */
@Getter
@Setter
@ToString
public class Result<T> {

    @Schema(description = "业务状态码", example = "200")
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

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> ok(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /** 只有提示、没有数据的成功场景，如保存成功、删除成功 */
    public static <T> Result<T> okMessage(String msg) {
        return new Result<>(200, msg);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }
}
