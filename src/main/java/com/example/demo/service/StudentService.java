package com.example.demo.service;

import com.example.demo.common.PageResult;
import com.example.demo.entity.Student;
import com.example.demo.object.dto.student.StudentQueryDTO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.object.vo.StudentDetailVO;



import java.util.List;

public interface StudentService {

    /** 新增学生（仅学生数据，账号由 UserService 创建） */
    boolean register(Student student);

    boolean delete(int studentId);

    boolean update(Student student);

    Student getById(int studentId);

    List<Student> listAll();

    PageResult<Student> findByPage(StudentQueryDTO query);;

    List<StudentCourseVO> findCourses(int studentId);

    /** 学生详情：带所选课程列表（一对多嵌套映射） */
    StudentDetailVO getDetail(int studentId);



}
//服务类接口

