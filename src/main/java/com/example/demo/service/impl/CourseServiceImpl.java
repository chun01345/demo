package com.example.demo.service.impl;

import com.example.demo.entity.Course;
import com.example.demo.mapper.CourseMapper;
import com.example.demo.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;


@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Override
    public boolean save(Course course) {
        return courseMapper.save(course) > 0;
    }
    @Override
    public boolean delete(Long id) {
        return courseMapper.deleteById(id) > 0;
    }
    @Override
    public boolean update(Course course) {
        return courseMapper.update(course) > 0;
    }
    @Override
    public Course getById(Long id) {
        return courseMapper.findById(id);
    }
    @Override
    public List<Course> listAll() {
        return courseMapper.findAll();
    }

}
