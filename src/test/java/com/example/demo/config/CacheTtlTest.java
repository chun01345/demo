package com.example.demo.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheWriter;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 缓存 TTL 抖动：每条写入在基础 TTL 上随机加 0~jitter 秒。
 */
class CacheTtlTest {

    @Test
    @DisplayName("抖动后的 TTL 在范围内，且不是固定值")
    void jitterWithinRangeAndVaries() {
        RedisCacheWriter.TtlFunction fn = CacheConfig.jitterTtl(Duration.ofMinutes(10), 120);

        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            long seconds = fn.getTimeToLive("key", "value").getSeconds();
            assertTrue(seconds >= 600 && seconds <= 720, "TTL 超出范围: " + seconds);
            seen.add(seconds);
        }
        assertTrue(seen.size() > 1, "TTL 应该有随机变化，实际只有: " + seen);
    }
}
