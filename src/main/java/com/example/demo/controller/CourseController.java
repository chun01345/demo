package com.example.demo.controller;

import com.example.demo.annotation.Role;
import com.example.demo.common.Code;
import com.example.demo.common.Result;
import com.example.demo.object.dto.course.CourseSaveDTO;
import com.example.demo.object.dto.course.CourseUpdateDTO;
import com.example.demo.object.vo.CourseVO;
import com.example.demo.object.converter.StudentandCourseConverter;
import com.example.demo.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "课程管理", description = "课程管理相关接口")
@Role("ADMIN")
@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Operation(summary = "查询所有课程")
    @GetMapping
    public Result<List<CourseVO>> findAll() {
        return new Result<>(Code.QUERY_OK, "查询成功",
                StudentandCourseConverter.toCourseVOList(courseService.listAll()));
    }

    @Operation(summary = "通过ID查询课程")
    @GetMapping("/{id}")
    public Result<CourseVO> getById(@PathVariable Long id) {
        return new Result<>(Code.QUERY_OK, "查询成功",
                StudentandCourseConverter.toVO(courseService.getById(id)));
    }

    @Operation(summary = "保存课程")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody CourseSaveDTO dto) {
        courseService.save(StudentandCourseConverter.toEntity(dto));
        return new Result<>(Code.SAVE_OK, "保存成功");
    }

    @Operation(summary = "更新课程")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CourseUpdateDTO dto) {
        courseService.update(StudentandCourseConverter.toEntity(dto));
        return new Result<>(Code.UPDATE_OK, "更新成功");
    }

    @Operation(summary = "通过ID删除课程")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return new Result<>(Code.DELETE_OK, "删除成功");
    }
}
