package com.example.demo.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 缓存降级：Redis 异常只记日志，不向业务抛。
 */
class CacheErrorHandlerTest {

    private final CacheErrorHandler handler = new CacheConfig().errorHandler();
    private final Cache cache = mock(Cache.class);

    CacheErrorHandlerTest() {
        when(cache.getName()).thenReturn("course:list");
    }

    @Test
    @DisplayName("读缓存异常被吞掉")
    void getErrorIsSwallowed() {
        assertDoesNotThrow(() ->
                handler.handleCacheGetError(new RuntimeException("redis down"), cache, "all"));
    }

    @Test
    @DisplayName("写缓存异常被吞掉")
    void putErrorIsSwallowed() {
        assertDoesNotThrow(() ->
                handler.handleCachePutError(new RuntimeException("redis down"), cache, "all", "value"));
    }

    @Test
    @DisplayName("删缓存异常被吞掉")
    void evictErrorIsSwallowed() {
        assertDoesNotThrow(() ->
                handler.handleCacheEvictError(new RuntimeException("redis down"), cache, "all"));
    }

    @Test
    @DisplayName("清空缓存异常被吞掉")
    void clearErrorIsSwallowed() {
        assertDoesNotThrow(() ->
                handler.handleCacheClearError(new RuntimeException("redis down"), cache));
    }
}
