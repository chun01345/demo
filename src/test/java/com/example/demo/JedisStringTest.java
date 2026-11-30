package com.example.demo;

import com.example.demo.entity.Course;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@Disabled("需要本地 Redis 服务，默认不参与构建；联调时手动去掉 @Disabled")
@SpringBootTest
class JedisStringTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final ObjectMapper objectMapper = new ObjectMapper();//json处理工具
    @Test
    public void testRedisTemplate() throws Exception {
        //创建对象
        Course course = new Course(1L, "Math", "Teacher A", 3, "This is a math class");
        //手动序列化
        String json = objectMapper.writeValueAsString(course);
        //写入数据
        stringRedisTemplate.opsForValue().set("course:12", json);
        //读取数据
        String jsonFromRedis = stringRedisTemplate.opsForValue().get("course:12");
        //反序列化
        Course courseFromRedis = objectMapper.readValue(jsonFromRedis, Course.class);
        System.out.println(courseFromRedis);
    }


    @Test
    void testHashMap(){
        stringRedisTemplate.opsForHash().put("user:400", "name", "胡歌");
        stringRedisTemplate.opsForHash().put("user:400", "age", "18");

        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries("user:400");
        System.out.println(entries);
    }
}