package com.example.demo;

import com.example.demo.common.utils.JwtUtils;
import com.example.demo.es.StudentSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchHitsImpl;
import org.springframework.data.elasticsearch.core.TotalHitsRelation;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 搜索接口测试：用 Mock 替换 StudentSearchService，不依赖真实 ES。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentSearchApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private StudentSearchService studentSearchService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String token() {
        Map<String, String> claims = new HashMap<>();
        claims.put("userId", "1");
        claims.put("role", "ADMIN");
        return JwtUtils.getToken(claims, JwtUtils.TYPE_ACCESS, 3600);
    }

    private SearchHits<?> emptyHits() {
        return new SearchHitsImpl<>(0L, TotalHitsRelation.EQUAL_TO, 0f, Duration.ZERO,
                null, null, List.of(), null, null, null);
    }

    @Test
    @DisplayName("搜索：未携带 token 返回 401")
    void searchWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/search/students").param("keyword", "张"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("搜索：带 token 返回统一结构")
    void searchWithToken() throws Exception {
        when(studentSearchService.search(anyString(), anyInt(), anyInt()))
                .thenReturn((SearchHits) emptyHits());

        mockMvc.perform(get("/api/v1/search/students")
                        .param("keyword", "张")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.list").isArray());
    }

    @Test
    @DisplayName("重建索引：返回同步条数")
    void rebuild() throws Exception {
        when(studentSearchService.rebuildIndex()).thenReturn(11);

        mockMvc.perform(post("/api/v1/search/rebuild")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(11));
    }
}
