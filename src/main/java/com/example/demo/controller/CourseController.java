package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.Course;
import com.example.demo.exception.BusinessException;
import com.example.demo.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping
    public Result findAll() {
        return new Result(Code.QUERY_OK, "查询成功", courseService.listAll());
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Course course = courseService.getById(id);
        if (course == null) {
            throw new BusinessException(Code.QUERY_ERR, "课程不存在");
        }
        return new Result(Code.QUERY_OK, "查询成功", course);
    }

    @PostMapping
    public Result save(@RequestBody Course course) {
        boolean res = courseService.save(course);
        return new Result(res ? Code.SAVE_OK : Code.SAVE_ERR, res ? "保存成功" : "保存失败");
    }

    @PutMapping
    public Result update(@RequestBody Course course) {
        boolean res = courseService.update(course);
        if (!res) {
            throw new BusinessException(Code.UPDATE_ERR, "要更新的课程不存在");
        }
        return new Result(Code.UPDATE_OK, "更新成功");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean res;
        try {
            res = courseService.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(Code.DELETE_ERR, "该课程还有学生选修，不能删除");
        }
        if (!res) {
            throw new BusinessException(Code.DELETE_ERR, "要删除的课程不存在");
        }
        return new Result(Code.DELETE_OK, "删除成功");
    }
}