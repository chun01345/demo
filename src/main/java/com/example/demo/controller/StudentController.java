package com.example.demo.controller;

import com.example.demo.annotation.Phone;
import com.example.demo.common.PageResult;
import com.example.demo.common.Result;
import com.example.demo.common.utils.JwtUtils;
import com.example.demo.entity.Student;
import com.example.demo.object.DTO.StudentSaveDTO;
import com.example.demo.object.DTO.StudentUpdateDTO;
import com.example.demo.object.VO.StudentCourseVO;
import com.example.demo.object.VO.StudentVO;
import com.example.demo.object.converter.converter;
import com.example.demo.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Payload;
import jakarta.validation.Valid;
import org.apache.catalina.User;
import org.apache.el.parser.Token;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Tag(name = "学生管理", description = "学生管理相关接口")
@Validated
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Operation(summary = "保存学生")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody StudentSaveDTO dto) {
        studentService.register(converter.toEntity(dto));
        return new Result<>(Code.SAVE_OK, "保存成功");
    }

    @Operation(summary = "更新学生")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody StudentUpdateDTO dto) {
        studentService.update(converter.toEntity(dto));
        return new Result<>(Code.UPDATE_OK, "更新成功");
        }

    @Operation(summary = "通过ID删除学生")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable int id) {
        studentService.delete(id);
        return new Result<>(Code.DELETE_OK, "删除成功");
    }

    @Operation(summary = "通过ID查询学生")
    @GetMapping("/{id}")
    public Result<StudentVO> getById(@PathVariable int id) {
        return new Result<>(Code.QUERY_OK, "查询成功",
                converter.toVO(studentService.getById(id)));}

    @Operation(summary = "查询所有学生")
    @GetMapping
    public Result<List<StudentVO>> findAll() {
        return new Result<>(Code.QUERY_OK, "查询成功",
                converter.toVOList(studentService.listAll()));
    }

    @Operation(summary = "检查手机号格式")
    @GetMapping("/check-phone")
    public Result<String> checkPhone(@Phone @RequestParam("phone") String phone) {
        return new Result<>(Code.QUERY_OK, "手机号格式正确", phone);
    }

    @Operation(summary = "分页查询学生")
    @GetMapping("/page")
    public Result<PageResult<StudentVO>> findPage(
            @Parameter(description = "页码，从 1 开始") @RequestParam(defaultValue = "1") int pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Student> page = studentService.findByPage(pageNum, pageSize);
        PageResult<StudentVO> voPage = new PageResult<>(
                page.getTotal(), page.getPage(), page.getSize(),
                converter.toVOList(page.getList()));
        return new Result<>(Code.QUERY_OK, "查询成功", voPage);
    }

    @Operation(summary = "查询学生选课信息")
    @GetMapping("/{id}/courses")
    public Result<List<StudentCourseVO>> courses(@PathVariable int id) {
        return new Result<>(Code.QUERY_OK, "查询成功", studentService.findCourses(id));
    }

    @GetMapping("/login")
    public Map<String, Object> login(String studentName, String password) {
        Map<String, Object> map = new HashMap<>();
        try {
            Student student = studentService.login(studentName, password);

            Map<String, String> payload = new HashMap<>();
            payload.put("studentId", String.valueOf(student.getStudentId()));
            payload.put("studentName", student.getStudentName());
            map.put("state", true);
            map.put("msg", "认证成功");
            map.put("token", JwtUtils.getToken(payload));
        } catch (Exception e) {
            map.put("state", false);
            map.put("msg", e.getMessage());
        }
        return map;
    }
}
