package com.example.demo.service.impl;

import com.example.demo.common.Code;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.EnrollmentMapper;
import com.example.demo.object.vo.CourseOptionVO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    /** 每个学生最多选课数 */
    private static final int MAX_COURSES = 10;

    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudentService studentService;

    @Override
    public List<CourseOptionVO> listAvailable(Long studentId) {
        return enrollmentMapper.listWithSelected(studentId);
    }

    @Override
    public void enroll(Long studentId, Long courseId) {
        // 课程不存在会抛业务异常
        courseService.getById(courseId);

        if (enrollmentMapper.countByStudent(studentId) >= MAX_COURSES) {
            throw new BusinessException(Code.PARAM_ERR, "最多选 " + MAX_COURSES + " 门课");
        }

        try {
            enrollmentMapper.insert(studentId, courseId);
        } catch (DuplicateKeyException e) {
            // uk_sc(student_id, course_id) 唯一键兜底
            throw new BusinessException(Code.PARAM_ERR, "已经选过这门课");
        }
    }

    @Override
    public void drop(Long studentId, Long courseId) {
        if (enrollmentMapper.delete(studentId, courseId) == 0) {
            throw new BusinessException(Code.PARAM_ERR, "没有选这门课");
        }
    }

    @Override
    public List<StudentCourseVO> myCourses(Long studentId) {
        return studentService.findCourses(studentId.intValue());
    }
}
