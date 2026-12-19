package com.example.demo.mapper;


import com.example.demo.entity.Course;

import java.util.List;

public interface CourseMapper {
    int update(Course course);

    int deleteById(Long courseId);

    int save(Course course);

    Course findById(Long courseId);

    List<Course> findAll();

}
