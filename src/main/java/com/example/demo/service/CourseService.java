package com.example.demo.service;

import com.example.demo.entity.Course;


import java.util.List;

public interface CourseService {
    boolean save(Course course);

    boolean delete(Long courseId);

    boolean update(Course course);

    Course getById(Long courseId);

    List<Course> listAll();

}
