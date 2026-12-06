package com.example.demo.controller;

import com.example.demo.annotation.Role;
import com.example.demo.common.Code;
import com.example.demo.common.Result;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.vo.CourseOptionVO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生个人中心：只操作 token 里的 studentId，不接受前端传学生 ID。
 */
@Tag(name = "我的", description = "学生个人中心：我的课程与选课")
@Role("STUDENT")
@RestController
@RequestMapping("/me")
public class MeController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Operation(summary = "我的课程与成绩")
    @GetMapping("/courses")
    public Result<List<StudentCourseVO>> myCourses(HttpServletRequest request) {
        return new Result<>(Code.QUERY_OK, "查询成功",
                enrollmentService.myCourses(currentStudentId(request)));
    }

    @Operation(summary = "可选课程（含是否已选）")
    @GetMapping("/courses/available")
    public Result<List<CourseOptionVO>> available(HttpServletRequest request) {
        return new Result<>(Code.QUERY_OK, "查询成功",
                enrollmentService.listAvailable(currentStudentId(request)));
    }

    @Operation(summary = "选课")
    @PostMapping("/courses/{courseId}")
    public Result<Void> enroll(HttpServletRequest request, @PathVariable Long courseId) {
        enrollmentService.enroll(currentStudentId(request), courseId);
        return new Result<>(Code.SAVE_OK, "选课成功");
    }

    @Operation(summary = "退课")
    @DeleteMapping("/courses/{courseId}")
    public Result<Void> drop(HttpServletRequest request, @PathVariable Long courseId) {
        enrollmentService.drop(currentStudentId(request), courseId);
        return new Result<>(Code.DELETE_OK, "退课成功");
    }

    private Long currentStudentId(HttpServletRequest request) {
        Object value = request.getAttribute("studentId");
        if (value == null) {
            throw new BusinessException(Code.QUERY_ERR, "当前账号未绑定学生信息");
        }
        return Long.valueOf(value.toString());
    }
}
