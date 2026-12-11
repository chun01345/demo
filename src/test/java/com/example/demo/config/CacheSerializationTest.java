package com.example.demo.config;

import com.example.demo.entity.Course;
import com.example.demo.entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * 缓存序列化：JSON 带类型信息，且支持 LocalDate / LocalDateTime。
 */
class CacheSerializationTest {

    private final RedisSerializer<Object> serializer = CacheConfig.jsonSerializer();

    @Test
    @DisplayName("Student 往返：类型和时间字段都不丢")
    void studentRoundTrip() {
        Student s = new Student();
        s.setStudentId(1L);
        s.setStudentSno("2024001");
        s.setStudentName("张三");
        s.setStudentAge(19);
        s.setStudentMajor("计算机科学与技术");
        s.setStudentEnrollDate(LocalDate.of(2024, 9, 1));
        s.setCreateTime(LocalDateTime.of(2024, 9, 1, 10, 0));

        Object back = serializer.deserialize(serializer.serialize(s));

        assertInstanceOf(Student.class, back);
        Student got = (Student) back;
        assertEquals("张三", got.getStudentName());
        assertEquals(LocalDate.of(2024, 9, 1), got.getStudentEnrollDate());
        assertEquals(LocalDateTime.of(2024, 9, 1, 10, 0), got.getCreateTime());
    }

    @Test
    @DisplayName("List<Course> 往返：元素类型能还原")
    void courseListRoundTrip() {
        Course c = new Course();
        c.setCourseId(1L);
        c.setCourseName("Java程序设计");
        c.setCourseTeacher("张三");
        c.setCourseTime(160);

        Object back = serializer.deserialize(serializer.serialize(new ArrayList<>(List.of(c))));

        assertInstanceOf(List.class, back);
        List<?> list = (List<?>) back;
        assertEquals(1, list.size());
        assertInstanceOf(Course.class, list.get(0));
        assertEquals("Java程序设计", ((Course) list.get(0)).getCourseName());
    }
}
