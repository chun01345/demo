package com.example.demo.object.converter;


import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import com.example.demo.object.dto.course.CourseSaveDTO;
import com.example.demo.object.dto.course.CourseUpdateDTO;
import com.example.demo.object.dto.login.RegisterDTO;
import com.example.demo.object.dto.student.StudentSaveDTO;
import com.example.demo.object.dto.student.StudentUpdateDTO;
import com.example.demo.object.vo.CourseVO;
import com.example.demo.object.vo.StudentVO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class StudentandCourseConverter {

    // 防止被实例化
    private StudentandCourseConverter() {
    }

    // ==================== 学生 ====================



    public static Student toEntity(StudentUpdateDTO dto) {
        Student s = new Student();
        s.setStudentId(dto.getStudentId());
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        String phone = dto.getStudentTelephone();
        s.setStudentTelephone(phone == null || phone.isBlank() ? null : phone.trim());
        return s;
    }

    /** 后台新增学生入参 → 学生实体（不创建登录账号） */
    public static Student toEntity(StudentSaveDTO dto) {
        Student s = new Student();
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        String phone = dto.getStudentTelephone();
        s.setStudentTelephone(phone == null || phone.isBlank() ? null : phone.trim());
        return s;
    }

    /** 注册入参 → 学生实体（只落 student 表，账号由 UserService 创建） */
    public static Student toEntity(RegisterDTO dto) {
        Student s = new Student();
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        String phone = dto.getStudentTelephone();
        s.setStudentTelephone(phone == null || phone.isBlank() ? null : phone.trim());
        return s;
    }
    public static StudentVO toVO(Student s) {
        if (s == null) {
            return null;
        }
        StudentVO vo = new StudentVO();
        vo.setStudentId(s.getStudentId());
        vo.setStudentSno(s.getStudentSno());
        vo.setStudentName(s.getStudentName());
        vo.setStudentAge(s.getStudentAge());
        vo.setStudentMajor(s.getStudentMajor());
        vo.setStudentEnrollDate(s.getStudentEnrollDate());
        vo.setStudentTelephone(s.getStudentTelephone());
        vo.setCreateTime(s.getCreateTime());
        vo.setUpdateTime(s.getUpdateTime());
        return vo;
    }

    public static List<StudentVO> toVOList(List<Student> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(StudentandCourseConverter::toVO).toList();
    }

    // ==================== 课程 ====================

    public static Course toEntity(CourseSaveDTO dto) {
        Course c = new Course();
        copy(dto, c);
        return c;
    }

    public static Course toEntity(CourseUpdateDTO dto) {
        Course c = new Course();
        c.setCourseId(dto.getCourseId());
        copy(dto, c);
        return c;
    }

    private static void copy(CourseSaveDTO dto, Course c) {
        c.setCourseName(dto.getCourseName());
        c.setCourseTeacher(dto.getCourseTeacher());
        // 实体的 courseTime 是 int，DTO 用 Integer 才能做 @NotNull 校验，这里兜个底
        c.setCourseTime(dto.getCourseTime() == null ? 0 : dto.getCourseTime());
        c.setCourseDescription(dto.getCourseDescription());
    }

    public static CourseVO toVO(Course c) {
        if (c == null) {
            return null;
        }
        CourseVO vo = new CourseVO();
        vo.setCourseId(c.getCourseId());
        vo.setCourseName(c.getCourseName());
        vo.setCourseTeacher(c.getCourseTeacher());
        vo.setCourseTime(c.getCourseTime());
        vo.setCourseDescription(c.getCourseDescription());
        return vo;
    }

    public static List<CourseVO> toCourseVOList(List<Course> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(StudentandCourseConverter::toVO).collect(Collectors.toList());
    }
}
