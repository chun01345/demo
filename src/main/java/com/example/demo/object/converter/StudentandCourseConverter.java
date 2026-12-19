package com.example.demo.object.converter;

import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import com.example.demo.object.dto.course.CourseSaveDTO;
import com.example.demo.object.dto.course.CourseUpdateDTO;
import com.example.demo.object.dto.student.StudentSaveDTO;
import com.example.demo.object.dto.student.StudentUpdateDTO;
import com.example.demo.object.vo.CourseVO;
import com.example.demo.object.vo.StudentVO;

import java.util.List;

public final class StudentandCourseConverter {

    // 防止被实例化
    private StudentandCourseConverter() {
    }

    // ==================== 学生 ====================

    /** 学生新增 / 修改 / 注册入参 → 学生实体（手机号去首尾空白，空串按未填处理） */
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

    /** 修改学生：先按公共字段转换，再带上主键 */
    public static Student toEntity(StudentUpdateDTO dto) {
        Student s = toEntity((StudentSaveDTO) dto);
        s.setStudentId(dto.getStudentId());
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
        if (list == null) {
            return List.of();
        }
        return list.stream().map(StudentandCourseConverter::toVO).toList();
    }

    // ==================== 课程 ====================

    public static Course toEntity(CourseSaveDTO dto) {
        Course c = new Course();
        c.setCourseName(dto.getCourseName());
        c.setCourseTeacher(dto.getCourseTeacher());
        // 实体的 courseTime 是 int，DTO 用 Integer 才能做 @NotNull 校验，这里兜个底
        c.setCourseTime(dto.getCourseTime() == null ? 0 : dto.getCourseTime());
        c.setCourseDescription(dto.getCourseDescription());
        return c;
    }

    public static Course toEntity(CourseUpdateDTO dto) {
        Course c = toEntity((CourseSaveDTO) dto);
        c.setCourseId(dto.getCourseId());
        return c;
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
        if (list == null) {
            return List.of();
        }
        return list.stream().map(StudentandCourseConverter::toVO).toList();
    }
}
