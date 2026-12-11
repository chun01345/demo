package com.example.demo.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 注解式缓存配置：
 * 1. RedisCacheManager：TTL、key 前缀、JSON 序列化；
 * 2. CacheErrorHandler：Redis 不可用时降级查库。
 */
@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    /** 统一前缀，方便 redis-cli 按 demo:cache:* 排查 */
    private static final String KEY_PREFIX = "demo:cache:";

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        GenericJackson2JsonRedisSerializer json = jsonSerializer();

        RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(jitterTtl(Duration.ofMinutes(30), 300))   // 默认 30 分钟，每条随机 +0~300 秒
                .prefixCacheNameWith(KEY_PREFIX)
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(json))
                .disableCachingNullValues();

        // 不同缓存不同 TTL：列表变得快，10 分钟；详情 30 分钟；每条写入时再加随机抖动
        Map<String, RedisCacheConfiguration> perCache = new HashMap<>();
        perCache.put("course:list", base.entryTtl(jitterTtl(Duration.ofMinutes(10), 120)));
        perCache.put("course:item", base.entryTtl(jitterTtl(Duration.ofMinutes(30), 300)));
        perCache.put("student:item", base.entryTtl(jitterTtl(Duration.ofMinutes(30), 300)));

        return RedisCacheManager.builder(factory)
                .cacheDefaults(base)
                .withInitialCacheConfigurations(perCache)
                .build();
    }

    /**
     * 在基础 TTL 上随机加 0~jitterSeconds 秒。
     * <p>
     * 注意用的是 {@link RedisCacheWriter.TtlFunction}（每次 put 都会调用），
     * 而不是在启动时算一次，这样同一批写入的 key 过期时间才会真正分散，避免雪崩。
     */
    static RedisCacheWriter.TtlFunction jitterTtl(Duration base, int jitterSeconds) {
        return (key, value) -> base.plusSeconds(ThreadLocalRandom.current().nextInt(jitterSeconds + 1));
    }

    /**
     * 缓存值序列化器：JSON + 类型信息（能还原 Student / List<Course>），
     * 并注册 JavaTimeModule，保证 LocalDate / LocalDateTime 能正常读写。
     */
    static GenericJackson2JsonRedisSerializer jsonSerializer() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        return new GenericJackson2JsonRedisSerializer(mapper);
    }

    /**
     * 缓存异常降级：Redis 挂掉时不再把异常抛给接口，
     * 而是记日志后回落到数据库，保证查询仍可用。
     */
    @Override
    public CacheErrorHandler errorHandler() {
        return new SimpleCacheErrorHandler() {

            @Override
            public void handleCacheGetError(RuntimeException ex, Cache cache, Object key) {
                log.warn("缓存读取失败，降级查库 cache={} key={} reason={}",
                        cache.getName(), key, ex.getMessage());
            }

            @Override
            public void handleCachePutError(RuntimeException ex, Cache cache, Object key, Object value) {
                log.warn("缓存写入失败 cache={} key={} reason={}",
                        cache.getName(), key, ex.getMessage());
            }

            @Override
            public void handleCacheEvictError(RuntimeException ex, Cache cache, Object key) {
                log.warn("缓存删除失败 cache={} key={} reason={}",
                        cache.getName(), key, ex.getMessage());
            }

            @Override
            public void handleCacheClearError(RuntimeException ex, Cache cache) {
                log.warn("缓存清空失败 cache={} reason={}",
                        cache.getName(), ex.getMessage());
            }
        };
    }
}
