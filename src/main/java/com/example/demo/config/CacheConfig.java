package com.example.demo.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 注解式缓存配置：
 * 用 Redis 作为 CacheManager，@Cacheable 的结果以 JSON 存进 Redis。
 * <p>
 * key 形如：demo:cache:course:list::all、demo:cache:course:item::3
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /** 统一前缀，方便 redis-cli 按 demo:cache:* 排查 */
    private static final String KEY_PREFIX = "demo:cache:";

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        // Boot 4 用 Jackson 3，GenericJacksonJsonRedisSerializer 与之匹配
        // enableUnsafeDefaultTyping：写入类型信息，反序列化时才能还原成 Course / List<Course>
        GenericJacksonJsonRedisSerializer json =
                GenericJacksonJsonRedisSerializer.builder()
                        .enableUnsafeDefaultTyping()
                        .build();

        RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .prefixCacheNameWith(KEY_PREFIX)
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(json))
                .disableCachingNullValues();

        // 不同缓存给不同 TTL：列表变得快，10 分钟；详情 30 分钟
        Map<String, RedisCacheConfiguration> perCache = new HashMap<>();
        perCache.put("course:list", base.entryTtl(Duration.ofMinutes(10)));
        perCache.put("course:item", base.entryTtl(Duration.ofMinutes(30)));

        // Spring Data Redis 4 默认异步写缓存：evict 只入队、不会立刻发 DEL，
        // 这里改成 immediateWrites(true)，保证 @CacheEvict 立即生效
        RedisCacheWriter writer = RedisCacheWriter.create(factory,
                configurer -> configurer.immediateWrites(true));

        return RedisCacheManager.RedisCacheManagerBuilder
                .fromCacheWriter(writer)
                .cacheDefaults(base)
                .withInitialCacheConfigurations(perCache)
                .build();
    }
}
