package com.example.demo.service;

import com.example.demo.entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学生服务层测试
 *
 * @SpringBootTest  启动完整 Spring 容器（会连真实数据库）
 * @Transactional   每个测试方法结束后自动回滚，不会污染数据库
 */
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
        assertEquals("2024001", student.getSno());
    }

    @Test
    @DisplayName("新增 + 查询 + 修改 + 删除：完整 CRUD 流程")
    void testCrud() {
        int before = studentService.listAll().size();

        // 1. 新增
        Student s = new Student();
        s.setSno("TEST999");
        s.setName("测试同学");
        s.setAge(20);
        s.setMajor("测试专业");
        s.setEnrollDate(LocalDate.of(2024, 9, 1));

        assertTrue(studentService.save(s), "新增应返回 true");
        assertEquals(before + 1, studentService.listAll().size(), "列表应多一条");

        // save 不返回主键，从列表里按学号找回来
        Student created = studentService.listAll().stream()
                .filter(it -> "TEST999".equals(it.getSno()))
                .findFirst()
                .orElse(null);
        assertNotNull(created, "新增后应能查到");
        assertNotNull(created.getId(), "数据库应已生成主键");

        // 2. 修改
        created.setName("改过的名字");
        created.setAge(21);
        assertTrue(studentService.update(created), "更新应返回 true");

        Student updated = studentService.getById(created.getId().intValue());
        assertEquals("改过的名字", updated.getName());
        assertEquals(21, updated.getAge());

        // 3. 删除
        assertTrue(studentService.delete(created.getId().intValue()), "删除应返回 true");
        assertNull(studentService.getById(created.getId().intValue()), "删除后应查不到");
    }

    @Test
    @DisplayName("更新不存在的 ID：返回 false")
    void testUpdateNonExistent() {
        Student ghost = new Student();
        ghost.setId(999999L);
        ghost.setSno("GHOST999");
        ghost.setName("ghost");
        ghost.setAge(1);
        ghost.setMajor("x");
        assertFalse(studentService.update(ghost));
    }

    @Test
    @DisplayName("删除不存在的 ID：返回 false")
    void testDeleteNonExistent() {
        assertFalse(studentService.delete(999999));
    }
}