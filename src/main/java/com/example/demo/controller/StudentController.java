package com.example.demo.controller;

import com.example.demo.annotation.Phone;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.entity.Student;
import com.example.demo.entity.StudentCourseVo;
import com.example.demo.exception.BusinessException;
import com.example.demo.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@Tag(name = "学生管理", description = "学生管理相关接口")
@Validated
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Operation(summary= "保存学生")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody Student student) {
        try {
            boolean res = studentService.save(student);
            return new Result<>(res ? Code.SAVE_OK : Code.SAVE_ERR, res ? "保存成功" : "保存失败");
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Code.SAVE_ERR, "学号已存在");
        }
    }

    @Operation(summary= "更新学生")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody Student student) {
        boolean res = studentService.update(student);
        return new Result<>(res ? Code.UPDATE_OK : Code.UPDATE_ERR, res ? "更新成功" : "更新失败");
    }
    @Operation(summary = "通过ID删除学生")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable int id) {
        boolean res = studentService.delete(id);
        if (!res) {
            throw new BusinessException(Code.DELETE_ERR, "要删除的学生不存在");
        } else {
            return new Result<>(Code.DELETE_OK, "删除成功");
        }
    }

    @Operation(summary = "查询所有学生")
    @GetMapping
    public Result<List<Student>> findAll() {
        List<Student> students = studentService.listAll();
        return new Result<>(Code.QUERY_OK, "查询成功", students);
    }

    @Operation(summary = "通过ID查询学生")
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable int id) {
        Student student = studentService.getById(id);
        if (student == null) {
            throw new BusinessException(Code.QUERY_ERR, "学生不存在");
        }
        return new Result<>(Code.QUERY_OK, "查询成功", student);
    }


    @Operation(summary = "检查手机号格式")
    @GetMapping("/check-phone")
    public Result<String> checkPhone(@Phone @RequestParam("phone") String phone) {
        return new Result<>(Code.QUERY_OK, "手机号格式正确", phone);
    }

    @ExceptionHandler(DataAccessException.class)
    public Result<Void> handleDataAccess(DataAccessException ex) {
        return Result.fail(Code.SYSTEM_ERR, "数据库操作失败");
    }

    @Operation(summary = "分页查询学生")
    @GetMapping("/page")
    public Result<PageResult<Student>> findPage(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        return new Result<>(Code.QUERY_OK, "查询成功", studentService.findByPage(pageNum, pageSize));
    }

    @Operation(summary = "查询学生选课信息")

    @GetMapping("/{id}/courses")
    public Result<List<StudentCourseVo>> courses(@PathVariable int id) {
        return new Result<>(Code.QUERY_OK, "查询成功", studentService.findCourses(id));
    }


}