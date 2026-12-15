package com.example.demo.service.impl;


import com.example.demo.common.PageResult;
import com.example.demo.common.Code;
import com.example.demo.entity.Student;
import com.example.demo.es.StudentDeletedEvent;
import com.example.demo.es.StudentSavedEvent;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.dto.student.StudentQueryDTO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.object.vo.StudentDetailVO;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;




@Slf4j
@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private ApplicationEventPublisher publisher;



    @Override
    public boolean register(Student student) {
        try {
            boolean ok = studentMapper.register(student) > 0;
            if (ok) {
                // 事务提交后由监听器同步到 ES
                publisher.publishEvent(new StudentSavedEvent(student));
            }
            return ok;
        } catch (DuplicateKeyException e) {
            // student 表有 uk_sno / uk_phone 两个唯一键，靠异常信息区分是哪个冲突
            throw new BusinessException(Code.PARAM_ERR, duplicateStudentMessage(e));
        }
    }

    /** 学号或手机号唯一键冲突时，给前端返回对应字段的提示 */
    private String duplicateStudentMessage(DuplicateKeyException e) {
        String detail = String.valueOf(e.getMessage());
        if (detail.contains("uk_phone")) {
            return "手机号已被使用";
        }
        if (detail.contains("uk_sno")) {
            return "学号已存在";
        }
        return "学号或手机号已存在";
    }

    @Override
    // 更新学生时，清除缓存
    @CacheEvict(cacheNames = "student:item", key = "#student.studentId")
    public boolean update(Student student) {
        int rows;
        try {
            rows = studentMapper.update(student);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Code.PARAM_ERR, duplicateStudentMessage(e));
        }
        if (rows == 0) {
            throw new BusinessException(Code.PARAM_ERR, "要更新的学生不存在");
        }
        // DTO 里没传的字段是 null，直接用会把 ES 里的旧值覆盖掉；重读整行再发事件
        Student latest = studentMapper.findById(student.getStudentId().intValue());
        if (latest != null) {
            publisher.publishEvent(new StudentSavedEvent(latest));
        }
        return true;
    }


    @Override
// 删除学生时，清除缓存
    @CacheEvict(cacheNames = "student:item", key = "#id")
    public boolean delete(int id) {
        try {
            if (studentMapper.deleteById(id) == 0) {
                throw new BusinessException(Code.PARAM_ERR, "要删除的学生不存在");
            }
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(Code.PARAM_ERR, conflictMessage(e));
        }
        publisher.publishEvent(new StudentDeletedEvent((long) id));
        return true;
    }

    /** 外键冲突 → 翻译成前端能看懂的原因 */
    private String conflictMessage(DataIntegrityViolationException e) {
        String detail = String.valueOf(e.getMostSpecificCause().getMessage());
        if (detail.contains("fk_user_student")) {
            return "该学生已绑定登录账号，请先删除账号";
        }
        if (detail.contains("student_course_ibfk_1")) {
            return "该学生还有选课记录，请先退课";
        }
        return "该学生存在关联数据，无法删除";
    }

    @Override
    @Cacheable(cacheNames = "student:item", key = "#id")
    public Student getById(int id) {
        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(Code.PARAM_ERR, "学生不存在");
        }
        return student;
    }

    @Override
    public List<Student> listAll() {
        log.info("查询所有学生");
        return studentMapper.findAll();
    }

    /*@Override
    public PageResult<Student> findByPage(int pageNum, int pageSize) {
        if (pageNum < 1) pageNum = 1;
        if (pageSize < 1) pageSize = 10;

        long total = studentMapper.count();
        List<Student> list = studentMapper.findByPage((pageNum - 1) * pageSize, pageSize);
        return new PageResult<>(total, pageNum, pageSize, list);
    }*/

    @Override
    public PageResult<Student> findByPage(StudentQueryDTO query) {
        if (query == null) {
            query = new StudentQueryDTO();
        }
        if (query.getPageNum() == null || query.getPageNum() < 1) {
            query.setPageNum(1);
        }
        if (query.getPageSize() == null || query.getPageSize() < 1) {
            query.setPageSize(10);
        }
        if (query.getPageSize() > 100) {
            throw BusinessException.param("每页最多 100 条");
        }

        long total = studentMapper.count(query);
        List<Student> list = studentMapper.findByPage(query);
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), list);
    }








    @Override
    public List<StudentCourseVO> findCourses(int studentId) {
        if (studentMapper.findById(studentId) == null) {
            throw new BusinessException(Code.PARAM_ERR, "学生不存在");
        }
        return studentMapper.findStudentCourses(studentId);
    }


    @Override
    public StudentDetailVO getDetail(int studentId) {
        StudentDetailVO detail = studentMapper.findDetailById(studentId);
        if (detail == null) {
            throw new BusinessException(Code.PARAM_ERR, "学生不存在");
        }
        return detail;
    }
}
