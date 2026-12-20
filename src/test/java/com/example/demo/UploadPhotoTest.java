package com.example.demo;

import com.example.demo.common.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 文件上传接口测试：正常上传 + 常见异常场景。
 * 上传目录重定向到 target/test-uploads，避免污染项目根目录的 uploads/。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "file.upload-dir=target/test-uploads")
class UploadPhotoTest {

    /** 1x1 透明 PNG，用于构造合法的图片内容 */
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==");

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;
    // 测试前初始化 mockMvc
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // 生成 token，模拟用户请求头
    private String token() {
        return JwtUtils.getToken(claims(), JwtUtils.TYPE_ACCESS, 3600);
    }
    // 携带 studentId, studentName
    private Map<String, String> claims() {
        Map<String, String> claims = new HashMap<>();
        claims.put("studentId", "1");
        claims.put("studentName", "张三");
        claims.put("role", "STUDENT");
        return claims;
    }

    @Test
    @DisplayName("上传图片成功：200 + 返回可访问 URL + 文件已落盘")
    void uploadOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "测试图.png", "image/png", PNG);

        mockMvc.perform(multipart("/api/v1/uploadPhoto")
                        .file(file)
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("上传成功"))
                .andExpect(jsonPath("$.data").value(containsString("/uploads/")))
                .andExpect(jsonPath("$.data").value(containsString(".png")));
    }

    @Test
    @DisplayName("非图片后缀：400 + 白名单提示")
    void uploadWrongSuffix() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "note.txt", "text/plain",
                "hello".getBytes());

        mockMvc.perform(multipart("/api/v1/uploadPhoto")
                        .file(file)
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("只支持 jpg/jpeg/png/gif"));
    }

    @Test
    @DisplayName("空文件：400 + 文件不能为空")
    void uploadEmpty() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        mockMvc.perform(multipart("/api/v1/uploadPhoto")
                        .file(file)
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("文件不能为空"));
    }

    @Test
    @DisplayName("没有 file 字段：400 + 缺少文件参数")
    void uploadMissingFile() throws Exception {
        mockMvc.perform(multipart("/api/v1/uploadPhoto")
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("缺少文件参数 file"));
    }

    @Test
    @DisplayName("未携带 token：401")
    void uploadWithoutToken() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", PNG);

        mockMvc.perform(multipart("/api/v1/uploadPhoto").file(file))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @DisplayName("上传后能通过 /uploads/** 访问到该文件")
    void uploadedFileIsReachable() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "访问验证.png", "image/png", PNG);

        String body = mockMvc.perform(multipart("/api/v1/uploadPhoto")
                        .file(file)
                        .header("Authorization", "Bearer " + token()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // data 形如 http://localhost/uploads/xxx.png，取路径段验证磁盘上确实存在
        String url = body.replaceAll(".*\"data\":\"(.*?)\".*", "$1");
        String name = url.substring(url.lastIndexOf('/') + 1);
        Path saved = Paths.get("target/test-uploads", name);
        if (!Files.exists(saved)) {
            throw new AssertionError("上传的文件没有落盘: " + saved.toAbsolutePath());
        }

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/uploads/" + name))
                .andExpect(status().isOk());
    }
}
