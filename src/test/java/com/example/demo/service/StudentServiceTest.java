package com.example.demo.service;

import com.example.demo.entity.Student;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.vo.StudentDetailVO;
import com.mysql.cj.log.Log;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@SpringBootTest
@Transactional
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    @Test
    @DisplayName("列表查询：应能查到数据")
    void testListAll() {
        List<Student> list = studentService.listAll();
        assertNotNull(list);
        assertFalse(list.isEmpty(), "列表不应为空");
    }

    @Test
    @DisplayName("按 ID 查询：存在的 ID 应返回学生")
    void testGetById() {
        Student student = studentService.getById(1);
        assertNotNull(student, "id=1 应该存在");
        assertEquals("2024001", student.getStudentSno());
    }

    @Test
    @DisplayName("新增 + 查询 + 修改 + 删除：完整 CRUD 流程")
    void testCRUD() {
        int before = studentService.listAll().size();
        // 1. 新增
        Student s = new Student();
        s.setStudentSno("TEST999");
        s.setStudentName("测试同学");
        s.setStudentAge(20);
        s.setStudentMajor("测试专业");
        s.setStudentEnrollDate(LocalDate.of(2024, 9, 1));

        assertTrue(studentService.register(s), "新增应返回 true");
        assertEquals(before + 1, studentService.listAll().size(), "列表应多一条");

        // save 不返回主键，从列表里按学号找回来
        Student created = studentService.listAll().stream()
                .filter(it -> "TEST999".equals(it.getStudentSno()))
                .findFirst()
                .orElse(null);
        assertNotNull(created, "新增后应能查到");
        assertNotNull(created.getStudentId(), "数据库应已生成主键");

        // 2. 修改
        created.setStudentName("改过的名字");
        created.setStudentAge(21);
        assertTrue(studentService.update(created), "更新应返回 true");

        Student updated = studentService.getById(created.getStudentId().intValue());
        assertEquals("改过的名字", updated.getStudentName());
        assertEquals(21, updated.getStudentAge());

        // 3. 删除
        assertTrue(studentService.delete(created.getStudentId().intValue()), "删除应返回 true");
        assertThrows(BusinessException.class,
                () -> studentService.getById(created.getStudentId().intValue()),
                "删除后查询应抛业务异常");
    }

    @Test
    @DisplayName("更新不存在的 ID：返回 false")
    void testUpdateNonExistent() {
        Student ghost = new Student();
        ghost.setStudentId(999999L);
        ghost.setStudentSno("GHOST999");
        ghost.setStudentName("ghost");
        ghost.setStudentAge(1);
        ghost.setStudentMajor("x");
        assertThrows(BusinessException.class, () -> studentService.update(ghost));
    }

    @Test
    @DisplayName("删除不存在的 ID：返回 false")
    void testDeleteNonExistent() {
        assertThrows(BusinessException.class, () -> studentService.delete(999999));
    }

    @Test
    @DisplayName("学生详情：一对多带出所选课程")
    void testDetailWithCourses() {
        StudentDetailVO detail = studentService.getDetail(3);
        assertNotNull(detail);
        assertEquals("王五", detail.getStudentName());
        assertEquals(2, detail.getCourses().size(), "id=3 应选了 2 门课");
    }

    @Test
    @DisplayName("学生详情：不存在的 ID 抛业务异常")
    void testDetailNotFound() {
        assertThrows(BusinessException.class, () -> studentService.getDetail(999999));
    }
}