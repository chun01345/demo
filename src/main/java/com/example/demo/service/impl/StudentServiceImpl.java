package com.example.demo.service.impl;


import cn.hutool.core.util.StrUtil;
import com.example.demo.common.PageResult;
import com.example.demo.common.Code;
import com.example.demo.entity.Student;
import com.example.demo.es.StudentDeletedEvent;
import com.example.demo.es.StudentSavedEvent;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ParamException;
import com.example.demo.object.dto.student.StudentQueryDTO;
import com.example.demo.object.vo.StudentCourseVO;
import com.example.demo.object.vo.StudentDetailVO;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.service.StudentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;




@Slf4j
@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    /** 学生详情缓存：key 前缀与 TTL */
    private static final String STUDENT_CACHE_PREFIX = "demo:cache:student:item:";
    private static final Duration STUDENT_CACHE_TTL = Duration.ofMinutes(30);

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private ApplicationEventPublisher publisher;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;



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
            throw new BusinessException(Code.SAVE_ERR, "学号已存在");
        }
    }

    @Override
    public boolean update(Student student) {
        if (studentMapper.update(student) == 0) {
            throw new BusinessException(Code.UPDATE_ERR, "要更新的学生不存在");
        }
        cacheDelete(STUDENT_CACHE_PREFIX + student.getStudentId());
        publisher.publishEvent(new StudentSavedEvent(student));
        return true;
    }


    @Override
    public boolean delete(int id) {
        if (studentMapper.deleteById(id) == 0) {
            throw new BusinessException(Code.DELETE_ERR, "要删除的学生不存在");
        }
        cacheDelete(STUDENT_CACHE_PREFIX + id);
        publisher.publishEvent(new StudentDeletedEvent((long) id));
        return true;
    }


    @Override
    public Student getById(int id) {
        String key = STUDENT_CACHE_PREFIX + id;

        String cached = cacheGet(key);
        if (StrUtil.isNotBlank(cached)) {
            try {
                return objectMapper.readValue(cached, Student.class);
            } catch (JsonProcessingException e) {
                // 缓存格式不对（比如改过实体字段）：删掉，回源查库
                log.warn("学生缓存反序列化失败，回源查库 key={} reason={}", key, e.getMessage());
                cacheDelete(key);
            }
        }

        Student student = studentMapper.findById(id);
        if (student == null) {
            throw new BusinessException(Code.QUERY_ERR, "学生不存在");
        }

        try {
            cacheSet(key, objectMapper.writeValueAsString(student));
        } catch (JsonProcessingException e) {
            log.warn("学生缓存写入失败 key={} reason={}", key, e.getMessage());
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
            throw new ParamException("每页最多 100 条");
        }

        long total = studentMapper.count(query);
        List<Student> list = studentMapper.findByPage(query);
        return new PageResult<>(total, query.getPageNum(), query.getPageSize(), list);
    }








    @Override
    public List<StudentCourseVO> findCourses(int studentId) {
        return studentMapper.findStudentCourses(studentId);
    }


    @Override
    public StudentDetailVO getDetail(int studentId) {
        StudentDetailVO detail = studentMapper.findDetailById(studentId);
        if (detail == null) {
            throw new BusinessException(Code.QUERY_ERR, "学生不存在");
        }
        return detail;
    }

    // ==================== 缓存读写（Redis 不可用时降级，不影响主流程） ====================

    private String cacheGet(String key) {
        try {
            return stringRedisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("学生缓存读取失败，降级查库 key={} reason={}", key, e.getMessage());
            return null;
        }
    }

    private void cacheSet(String key, String value) {
        try {
            stringRedisTemplate.opsForValue().set(key, value, STUDENT_CACHE_TTL);
        } catch (Exception e) {
            log.warn("学生缓存写入失败 key={} reason={}", key, e.getMessage());
        }
    }

    private void cacheDelete(String key) {
        try {
            stringRedisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("学生缓存删除失败 key={} reason={}", key, e.getMessage());
        }
    }
}
