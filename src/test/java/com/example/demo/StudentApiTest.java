package com.example.demo;

import com.example.demo.common.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)//避免端口占用冲突
class StudentApiTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    /*
    * mock的使用方式
    * */
//    @Test
//    public void testMock() throws Exception {
//        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/url"))
//                .andExpect(MockMvcResultMatchers.status().isOk());//添加预期,实际不符则报错
//                .andDo(MockMvcResultHandlers.print()); // 打印结果
//                .andReturn(); // 返回结果
//    }

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private Map<String, String> adminclaims() {
        Map<String, String> payload = new HashMap<>();
        payload.put("userId", "1");
        payload.put("role", "ADMIN");
        return payload;
    }

    private Map<String, String> studentClaims() {
        Map<String, String> payload = new HashMap<>();
        payload.put("userId", "2");
        payload.put("role", "STUDENT");
        payload.put("studentId", "1");
        return payload;
    }

    private String token() {
        return JwtUtils.getToken(adminclaims(), JwtUtils.TYPE_ACCESS, 3600);
    }

    private String studentToken() {
        return JwtUtils.getToken(studentClaims(), JwtUtils.TYPE_ACCESS, 3600);
    }

    private String refreshToken() {
        return JwtUtils.getToken(adminclaims(), JwtUtils.TYPE_REFRESH, 3600);
    }

    @Test
    @DisplayName("未携带 token：401 + 统一响应")
    void unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("登录成功：40001 + token")
    void loginOk() throws Exception {
        mockMvc.perform(post("/api/v1/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"2024001\",\"password\":\"123456\"}"
                                .getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty());
    }

    @Test
    @DisplayName("登录失败：密码错误 400")
    void loginFail() throws Exception {
        mockMvc.perform(post("/api/v1/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userName\":\"2024001\",\"password\":\"wrong\"}"
                                .getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("带 Bearer token：查询成功")
    void listWithToken() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))//解析为json对象获取对应的数据
                .andExpect(jsonPath("$.data").isArray());//解析为json对象获取对应的数据
    }

    @Test
    @DisplayName("注册手机号非法：400 + 字段提示")
    void registerInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("{\"studentSno\":\"T9999\",\"studentName\":\"x\","
                                + "\"password\":\"123456\",\"studentAge\":20,"
                                + "\"studentTelephone\":\"123\"}")
                                .getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("手机号格式不正确"));
    }

    @Test
    @DisplayName("refresh token 不能调用业务接口：401")
    void refreshCannotAccessApi() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                        .header("Authorization", "Bearer " + refreshToken()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("分页参数超限：400 + 业务提示")
    void pageSizeTooLarge() throws Exception {
        mockMvc.perform(get("/api/v1/students/page?pageSize=999")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("每页最多 100 条"));
    }

    @Test
    @DisplayName("用 refresh token 换新 access token")
    void refreshOk() throws Exception {
        mockMvc.perform(post("/api/v1/users/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(("{\"refreshToken\":\"" + refreshToken() + "\"}")
                                .getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("学生访问管理接口：403")
    void studentForbiddenOnAdminApi() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                        .header("Authorization", "Bearer " + studentToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    @DisplayName("学生查看自己的课程：200")
    void studentMyCourses() throws Exception {
        mockMvc.perform(get("/api/v1/me/courses")
                        .header("Authorization", "Bearer " + studentToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("管理员访问学生个人中心：403")
    void adminForbiddenOnMe() throws Exception {
        mockMvc.perform(get("/api/v1/me/courses")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }
}