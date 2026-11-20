package com.example.demo.service.impl;


import com.example.demo.common.PageResult;
import com.example.demo.entity.Student;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service

public class StudentServiceImpl implements StudentService {
    @Autowired
    private StudentMapper studentMapper;


    @Override
    public boolean save(Student student) {
        return studentMapper.save(student) > 0;
    }

    @Override
    public boolean delete(int id) {
        return studentMapper.deleteById(id) > 0;
    }

    @Override
    public boolean update(Student student) {
        return studentMapper.update(student) > 0;
    }

    @Override
    public Student getById(int id) {
        return studentMapper.findById(id);
    }

    @Override
    public List<Student> listAll() {
        return studentMapper.findAll();
    }
    @Override
    public PageResult<Student> findPage(int pageNum, int pageSize) {
        return null;
    }

}
