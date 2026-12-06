package com.example.demo.service;

import com.example.demo.object.vo.CourseOptionVO;
import com.example.demo.object.vo.StudentCourseVO;

import java.util.List;

public interface EnrollmentService {

        List<CourseOptionVO> listAvailable(Long studentId);
        void enroll(Long studentId, Long courseId);
        void drop(Long studentId, Long courseId);

        List<StudentCourseVO> myCourses(Long studentId);

}
