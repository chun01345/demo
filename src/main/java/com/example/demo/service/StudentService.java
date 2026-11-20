package com.example.demo.service;

import com.example.demo.common.PageResult;
import com.example.demo.entity.Student;

import java.util.List;

public interface StudentService {


    //返回值改为boolen
    boolean save(Student student);
    boolean delete(int id);
    boolean update(Student student);
    Student getById(int id);
    List<Student> listAll();
    PageResult<Student> findPage(int pageNum, int pageSize);
}
//服务类接口

