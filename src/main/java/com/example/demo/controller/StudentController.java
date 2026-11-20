package com.example.demo.controller;

import com.example.demo.annotation.Phone;
import com.example.demo.common.Result;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessException;
import com.example.demo.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @PostMapping
    public Result save(@Valid @RequestBody Student student) {
        try {
            boolean res = studentService.save(student);
            return new Result(res ? Code.SAVE_OK : Code.SAVE_ERR, res ? "保存成功" : "保存失败");
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Code.SAVE_ERR, "学号已存在");
        }
    }

    @PutMapping
    public Result update(@Valid @RequestBody Student student) {
        boolean res = studentService.update(student);
        return new Result(res ? Code.UPDATE_OK : Code.UPDATE_ERR, res ? "更新成功" : "更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable int id) {
        boolean res = studentService.delete(id);
        if (!res) {
            throw new BusinessException(Code.DELETE_ERR, "要删除的学生不存在");
        } else {
            return new Result(Code.DELETE_OK, "删除成功");
        }
    }

    @GetMapping
    public Result findAll() {
        List<Student> students = studentService.listAll();
        return new Result(Code.QUERY_OK, "查询成功", students);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable int id) {
        Student student = studentService.getById(id);
        if (student == null) {
            throw new BusinessException(Code.QUERY_ERR, "学生不存在");
        }
        return new Result(Code.QUERY_OK, "查询成功", student);
    }


    @GetMapping("/check-phone")
    public Result checkPhone(@Phone @RequestParam("phone") String phone) {
        return new Result(Code.QUERY_OK, "手机号格式正确", phone);
    }

    @ExceptionHandler(DataAccessException.class)
    public Result handleDataAccess(DataAccessException ex) {
        return Result.fail(Code.SYSTEM_ERR, "数据库操作失败");
    }

    @GetMapping("/page")
    public Result findPage(@RequestParam int pageNum, @RequestParam int pageSize) {
        return new Result(Code.QUERY_OK, "查询成功", studentService.findByPage(pageNum, pageSize));
    }

    @GetMapping("/{id}/courses")
    public Result courses(@PathVariable int id) {
        return new Result(Code.QUERY_OK, "查询成功", studentService.findCourses(id));
    }


}