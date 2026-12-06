package com.example.demo.config;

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
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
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
@Slf4j
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    /** 统一前缀，方便 redis-cli 按 demo:cache:* 排查 */
    private static final String KEY_PREFIX = "demo:cache:";

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory factory) {
        // Boot 3 / Spring Data Redis 3.x 用 Jackson 2 序列化器
        // 它默认写入类型信息，反序列化时才能还原成 Course / List<Course>
        GenericJackson2JsonRedisSerializer json = new GenericJackson2JsonRedisSerializer();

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

        // Boot 3 的缓存写是同步的，@CacheEvict 会立即发 DEL
        return RedisCacheManager.builder(factory)
                .cacheDefaults(base)
                .withInitialCacheConfigurations(perCache)
                .build();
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
