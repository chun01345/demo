package com.example.demo.object.converter;


import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import com.example.demo.object.dto.*;
import com.example.demo.object.vo.CourseVO;
import com.example.demo.object.vo.StudentVO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class StudentandCourseConverter {

    private StudentandCourseConverter() {
    }

    // ==================== 学生 ====================

    public static Student toEntity(StudentSaveDTO dto) {
        Student s = new Student();
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        s.setStudentPassword(dto.getPassword());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        s.setStudentTelephone(dto.getStudentTelephone());
        return s;
    }

    public static Student toEntity(StudentUpdateDTO dto) {
        Student s = new Student();
        s.setStudentId(dto.getStudentId());
        s.setStudentSno(dto.getStudentSno());
        s.setStudentName(dto.getStudentName());
        // 修改时密码可以为空：为空表示不改密码，Service 会跳过
        s.setStudentPassword(dto.getPassword());
        s.setStudentAge(dto.getStudentAge());
        s.setStudentMajor(dto.getStudentMajor());
        s.setStudentEnrollDate(dto.getStudentEnrollDate());
        s.setStudentTelephone(dto.getStudentTelephone());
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
        return list.stream().map(StudentandCourseConverter::toVO).collect(Collectors.toList());
    }


    public static StudentQueryDTO toDTO(StudentQueryDTO dto) {

        Student s = new Student();
        s.setStudentName(dto.getStudentName());
        s.setStudentMajor(dto.getStudentMajor());

        return dto;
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
