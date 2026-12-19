package com.example.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.util.List;

/**
 * 通用分页返回结构。
 *
 * @param <T> 列表元素类型
 */
@Getter
public class
PageResult<T> {

    @Schema(description = "总记录数")
    private final long total;

    @Schema(description = "当前页码，从 1 开始")
    private final int page;

    @Schema(description = "每页条数")
    private final int size;

    @Schema(description = "总页数")
    private final int totalPages;

    @Schema(description = "当前页数据")
    private final List<T> list;

    public PageResult(long total, int page, int size, List<T> list) {
        this.total = total;
        this.page = page;
        this.size = size;
        this.list = list;
        this.totalPages = size <= 0 ? 0 : (int) ((total + size - 1) / size);
    }

}
