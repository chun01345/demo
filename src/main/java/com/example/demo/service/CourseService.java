package com.example.demo.service;

import com.example.demo.entity.Course;

import java.util.List;

public interface CourseService {
    boolean save(Course course);

    boolean delete(Long id);

    boolean update(Course course);

    Course getById(Long id);

    List<Course> listAll();

}
