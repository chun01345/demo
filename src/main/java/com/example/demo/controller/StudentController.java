package com.example.demo.controller;

import com.example.demo.annotation.Phone;
import com.example.demo.annotation.Role;
import com.example.demo.common.Code;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.dto.student.StudentQueryDTO;
import com.example.demo.object.dto.student.StudentSaveDTO;
import com.example.demo.object.dto.student.StudentUpdateDTO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.object.vo.StudentDetailVO;
import com.example.demo.object.vo.StudentVO;
import com.example.demo.object.converter.StudentandCourseConverter;
import com.example.demo.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "学生管理", description = "学生管理相关接口")
@Role("ADMIN")
@Validated
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Operation(summary = "新增学生")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody StudentSaveDTO dto) {
        if (!studentService.register(StudentandCourseConverter.toEntity(dto))) {
            throw new BusinessException(Code.PARAM_ERR, "学生信息保存失败");
        }
        return new Result<>(Code.SUCCESS, "保存成功");
    }

    @Operation(summary = "更新学生")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody StudentUpdateDTO dto) {
        studentService.update(StudentandCourseConverter.toEntity(dto));
        return new Result<>(Code.SUCCESS, "更新成功");
        }

    @Operation(summary = "通过ID删除学生")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable int id) {
        studentService.delete(id);
        return new Result<>(Code.SUCCESS, "删除成功");
    }

    @Operation(summary = "通过ID查询学生")
    @GetMapping("/{id}")
    public Result<StudentVO> getById(@PathVariable int id) {
        return new Result<>(Code.SUCCESS, "查询成功",
                StudentandCourseConverter.toVO(studentService.getById(id)));}

    @Operation(summary = "查询所有学生")
    @GetMapping
    public Result<List<StudentVO>> findAll() {
        return new Result<>(Code.SUCCESS, "查询成功",
                StudentandCourseConverter.toVOList(studentService.listAll()));
    }

    @Operation(summary = "检查手机号格式")
    @GetMapping("/check-phone")
    public Result<String> checkPhone(@Phone @RequestParam("phone") String phone) {
        return new Result<>(Code.SUCCESS, "手机号格式正确", phone);
    }

    @Operation(summary = "分页查询学生")
    @GetMapping("/page")
    public Result<PageResult<StudentVO>> findPage(StudentQueryDTO query) {
        PageResult<Student> page = studentService.findByPage(query);
        PageResult<StudentVO> voPage = new PageResult<>(
                page.getTotal(), page.getPage(), page.getSize(),
                StudentandCourseConverter.toVOList(page.getList()));
        return new Result<>(Code.SUCCESS, "查询成功", voPage);
    }

    @Operation(summary = "查询学生选课信息")
    @GetMapping("/{id}/courses")
    public Result<List<StudentCourseVO>> courses(@PathVariable int id) {
        return new Result<>(Code.SUCCESS, "查询成功", studentService.findCourses(id));
    }

    @Operation(summary = "学生详情（含选课列表）")
    @GetMapping("/{id}/detail")
    public Result<StudentDetailVO> detail(@PathVariable int id) {
        return new Result<>(Code.SUCCESS, "查询成功", studentService.getDetail(id));
    }


}
