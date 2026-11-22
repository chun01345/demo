package com.example.demo.mapper;


import com.example.demo.entity.Student;
import com.example.demo.entity.StudentCourseVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudentMapper {


        int update(Student student);

        int deleteById(int studentId);

        int save(Student student);

        Student findById(int studentId);

        List<Student> findAll();

        List<StudentCourseVo> findStudentCourses(int studentId);

        long count();

        List<Student> findByPage(@Param("start") int start, @Param("size") int size);
}
