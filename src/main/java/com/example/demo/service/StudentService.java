package com.example.demo.service;

import com.example.demo.common.PageResult;
import com.example.demo.entity.Student;
import com.example.demo.object.VO.StudentCourseVO;



import java.util.List;

public interface StudentService {


    boolean delete(int studentId);

    boolean update(Student student);

    Student getById(int studentId);

    List<Student> listAll();

    PageResult<Student> findByPage(int pageNum, int pageSize);

    List<StudentCourseVO> findCourses(int studentId);

    Student login(String studentName, String password);

    boolean register(Student student);

}
//服务类接口

