package com.example.demo.service.impl;


import com.example.demo.common.PageResult;
import com.example.demo.controller.Code;
import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.VO.StudentCourseVO;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {
    @Autowired
    private StudentMapper studentMapper;


    @Override
    public boolean save(Student student) {
        try {
            return studentMapper.save(student) > 0;
        }catch (DuplicateKeyException e){
            throw new BusinessException(Code.SAVE_ERR, "学号已存在");
        }

    }
    @Override
    public boolean update(Student student) {
        if (studentMapper.update(student) == 0) {// 影响 0 行 = id 不存在
            throw new BusinessException(Code.UPDATE_ERR, "要更新的学生不存在");
        }
        return true;
    }

    @Override
    public boolean delete(int id) {
        if (studentMapper.deleteById(id) == 0) {
            throw new BusinessException(Code.DELETE_ERR, "要删除的学生不存在");
        }
        return true;
    }


    @Override
    public Student getById(int id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(Code.QUERY_ERR, "学生不存在");
        }
        return student;
    }

    @Override
    public List<Student> listAll() {
        return studentMapper.findAll();
    }

    @Override
    public PageResult<Student> findByPage(int pageNum, int pageSize) {
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 10;

        long total = studentMapper.count();
        List<Student> list = studentMapper.findByPage((pageNum - 1) * pageSize, pageSize);
        return new PageResult<>(total, pageNum, pageSize, list);
    }



    @Override
    public List<StudentCourseVO> findCourses(int studentId) {
        return studentMapper.findStudentCourses(studentId);
    }


}
