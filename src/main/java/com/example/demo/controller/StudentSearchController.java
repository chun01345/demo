package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.es.StudentDoc;
import com.example.demo.es.StudentSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生搜索接口（ES）。
 */
@Tag(name = "搜索", description = "基于 Elasticsearch 的学生搜索")
@RestController
@RequestMapping("/search")
public class StudentSearchController {

    @Autowired
    private StudentSearchService studentSearchService;

    @Operation(summary = "搜索学生")
    @GetMapping("/students")
    public Result<Map<String, Object>> search(
            @RequestParam("keyword") String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        SearchHits<StudentDoc> hits = studentSearchService.search(keyword, pageNum, pageSize);

        List<Map<String, Object>> list = hits.getSearchHits().stream().map(h -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("studentId", h.getContent().getStudentId());
            item.put("studentName", h.getContent().getStudentName());
            item.put("studentSno", h.getContent().getStudentSno());
            item.put("studentMajor", h.getContent().getStudentMajor());
            item.put("highlight", h.getHighlightField("studentName"));
            return item;
        }).toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", hits.getTotalHits());
        data.put("list", list);
        return Result.ok("查询成功", data);
    }

    @Operation(summary = "全量重建搜索索引")
    @PostMapping("/rebuild")
    public Result<Integer> rebuild() {
        return Result.ok("重建完成", studentSearchService.rebuildIndex());
    }
}
