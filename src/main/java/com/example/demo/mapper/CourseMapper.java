package com.example.demo.mapper;


import com.example.demo.entity.Course;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CourseMapper {
    int update(Course course);

    int deleteById(Long id);

    int save(Course course);

    Course findById(Long id);

    List<Course> findAll();

}
