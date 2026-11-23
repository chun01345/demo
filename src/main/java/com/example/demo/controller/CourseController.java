package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Course;
import com.example.demo.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "课程管理", description = "课程管理相关接口")
@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Operation(summary = "查询所有课程")
    @GetMapping
    public Result<List<Course>> findAll() {
        return new Result<>(Code.QUERY_OK, "查询成功", courseService.listAll());
    }

    @Operation(summary = "通过ID查询课程")
    @GetMapping("/{id}")
    public Result<Course> getById(@PathVariable Long id) {
        return new Result<>(Code.QUERY_OK, "查询成功", courseService.getById(id));
    }

    @Operation(summary = "保存课程")
    @PostMapping
    public Result<Void> save(@RequestBody Course course) {
        courseService.save(course);
        return new Result<>(Code.SAVE_OK, "保存成功");
    }

    @Operation(summary = "更新课程")
    @PutMapping
    public Result<Void> update(@RequestBody Course course) {
        courseService.update(course);
        return new Result<>(Code.UPDATE_OK, "更新成功");
    }

    @Operation(summary = "通过ID删除课程")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return new Result<>(Code.DELETE_OK, "删除成功");
    }
}
