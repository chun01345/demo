package com.example.demo.mapper;


import com.example.demo.entity.Student;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.object.vo.StudentDetailVO;
import org.apache.ibatis.annotations.*;

import java.util.List;import com.example.demo.object.dto.StudentQueryDTO;

@Mapper
public interface StudentMapper {


        int update(Student student);

        int deleteById(int studentId);

        Student findById(int studentId);

        List<Student> findAll();

        List<StudentCourseVO> findStudentCourses(int studentId);

        StudentDetailVO findDetailById(@Param("studentId") int studentId);

        long count(StudentQueryDTO query);

        List<Student> findByPage(StudentQueryDTO query);

        Student findByName(@Param("studentName") String studentName);

        int register(Student student);
}
