package com.example.demo.service.impl;

import com.example.demo.entity.Course;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.CourseMapper;
import com.example.demo.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;
    @Cacheable(cacheNames = "course:list", key = "'all'")
    @Override
    public List<Course> listAll() {
        return courseMapper.findAll();
    }
    @CacheEvict(cacheNames = "course:list", key = "'all'")
    @Override
    public void save(Course course) {
        if (courseMapper.save(course) == 0) {
            throw BusinessException.param("保存课程失败");
        }
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "course:list", key = "'all'"),
            @CacheEvict(cacheNames = "course:item", key = "#course.courseId")
    })
    @Override
    public boolean update(Course course) {
        if (courseMapper.update(course) == 0) {
            throw BusinessException.param("要更新的课程不存在");
        }
        return true;
    }

    @Caching(evict = {
            @CacheEvict(cacheNames = "course:list", key = "'all'"),
            @CacheEvict(cacheNames = "course:item", key = "#id")
    })
    @Override
    public boolean delete(Long id) {
        int rows;
        try {
            rows = courseMapper.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // 外键约束：还有学生选这门课
            throw BusinessException.param("该课程还有学生选修，不能删除");
        }
        if (rows == 0) {
            throw BusinessException.param("要删除的课程不存在");
        }
        return true;
    }

    @Cacheable(cacheNames = "course:item", key = "#id")
    @Override
    public Course getById(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw BusinessException.param("课程不存在");
        }
        return course;
    }


}
