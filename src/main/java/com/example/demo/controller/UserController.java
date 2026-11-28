package com.example.demo.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.common.Code;
import com.example.demo.common.Result;
import com.example.demo.common.utils.JwtUtils;
import com.example.demo.entity.User;
import com.example.demo.object.dto.LoginDTO;
import com.example.demo.object.dto.RefreshTokenDTO;
import com.example.demo.object.dto.RegisterDTO;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 账号接口：登录、注册、刷新令牌。
 * 学生数据由 StudentController 负责，这里只管登录态。
 */
@Tag(name = "账号", description = "登录、注册、刷新令牌")
@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {

    /** access 有效期：2 小时 */
    private static final long ACCESS_TTL = 2 * 3600L;

    /** refresh 有效期：7 天 */
    private static final long REFRESH_TTL = 7 * 24 * 3600L;

    @Autowired
    private UserService userService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        User user = userService.loginByPassword(dto.getUserName(), dto.getPassword());

        // 只放身份信息，不放密码
        Map<String, String> claims = new HashMap<>();
        claims.put("userId", String.valueOf(user.getId()));
        claims.put("role", user.getRole());
        if (user.getStudentId() != null) {
            claims.put("studentId", String.valueOf(user.getStudentId()));
        }

        String access = JwtUtils.getToken(claims, JwtUtils.TYPE_ACCESS, ACCESS_TTL);
        String refresh = JwtUtils.getToken(claims, JwtUtils.TYPE_REFRESH, REFRESH_TTL);

        Map<String, Object> data = new HashMap<>();
        data.put("tokenType", "Bearer");
        data.put("accessToken", access);
        data.put("refreshToken", refresh);
        data.put("expiresIn", (int) ACCESS_TTL);

        log.info("用户登录成功 userId={} role={}", user.getId(), user.getRole());
        return new Result<>(Code.LOGIN_OK, "登录成功", data);
    }

    @Operation(summary = "注册学生账号")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return new Result<>(Code.SAVE_OK, "注册成功");
    }

    @Operation(summary = "刷新 access token")
    @PostMapping("/refresh")
    public Result<Map<String, Object>> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        DecodedJWT jwt = JwtUtils.verify(dto.getRefreshToken(), JwtUtils.TYPE_REFRESH);

        Map<String, String> claims = new HashMap<>();
        claims.put("userId", jwt.getClaim("userId").asString());
        String role = jwt.getClaim("role").asString();
        if (role != null) {
            claims.put("role", role);
        }
        String studentId = jwt.getClaim("studentId").asString();
        if (studentId != null) {
            claims.put("studentId", studentId);
        }

        String access = JwtUtils.getToken(claims, JwtUtils.TYPE_ACCESS, ACCESS_TTL);

        Map<String, Object> data = new HashMap<>();
        data.put("tokenType", "Bearer");
        data.put("accessToken", access);
        data.put("expiresIn", (int) ACCESS_TTL);
        return new Result<>(200, "刷新成功", data);
    }
}
