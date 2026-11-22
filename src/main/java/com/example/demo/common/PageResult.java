package com.example.demo.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 通用分页返回结构。
 *
 * @param <T> 列表元素类型
 */
public class PageResult<T> {

    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private long total;
    /**
     * 当前页码，从 1 开始
     */
    @Schema(description = "当前页码，从 1 开始")
    private int page;
    /**
     * 每页条数
     */
    @Schema(description = "每页条数")
    private int size;
    /**
     * 总页数
     */
    @Schema(description = "总页数")
    private int totalPages;
    /**
     * 当前页数据
     */
    @Schema(description = "当前页数据")
    private List<T> list;

    public PageResult(long total, int page, int size, List<T> list) {
        this.total = total;
        this.page = page;
        this.size = size;
        this.list = list;
        this.totalPages = size <= 0 ? 0 : (int) ((total + size - 1) / size);
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public List<T> getList() {
        return list;
    }
}

