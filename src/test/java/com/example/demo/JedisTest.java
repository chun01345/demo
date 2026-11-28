package com.example.demo;

import com.example.demo.entity.Course;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

@Disabled("需要本地 Redis 服务，默认不参与构建；联调时手动去掉 @Disabled")
@SpringBootTest
class JedisTest {
/*
    @Autowired
    private StringRedisTemplate redis;   // 直接注入，不用自己建

    @Test
    void testString() {
        //创建hash表
        redis.opsForValue().set("user:1", "Kyle");
        redis.opsForHash().put("user", "name", "Kyle");
        System.out.println(redis.opsForHash().get("user", "name"));

    }

    @AfterEach
    void close(){
        if(redis != null){
            //关闭连接
            redis.getConnectionFactory().getConnection().close();
        }*/

    /**
     *
     *//*
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void testRedisTemplate() {
//        stringRedisTemplate.opsForValue().set("key", "hello");
//        System.out.print(stringRedisTemplate.opsForValue().get("key"));  // hello
        stringRedisTemplate.opsForValue().set("class:1",new Course( "Math", "Teacher A", 3, "This is a math class"));
    }*/
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    public void testRedisTemplate() {
        redisTemplate.opsForValue().set("class:1", new Course(6L,"Math", "Teacher A", 3, "This is a math class"));
        System.out.println(redisTemplate.opsForValue().get("class:1"));
    }
}