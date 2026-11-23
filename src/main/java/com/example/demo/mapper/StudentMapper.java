package com.example.demo.mapper;


import com.example.demo.entity.Student;
import com.example.demo.object.VO.StudentCourseVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface StudentMapper {


        int update(Student student);

        int deleteById(int studentId);

        Student findById(int studentId);

        List<Student> findAll();

        List<StudentCourseVO> findStudentCourses(int studentId);

        long count();

        List<Student> findByPage(@Param("start") int start, @Param("size") int size);

        Student findByName(@Param("studentName") String studentName);

        int register(Student student);
}
