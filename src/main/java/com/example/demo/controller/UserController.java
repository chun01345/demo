package com.example.demo.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.annotation.Phone;
import com.example.demo.common.Result;
import com.example.demo.common.utils.JwtUtils;
import com.example.demo.entity.User;
import com.example.demo.object.dto.login.ChangePasswordDTO;
import com.example.demo.object.dto.login.CodeLoginDTO;
import com.example.demo.object.dto.login.LoginDTO;
import com.example.demo.object.dto.login.RefreshTokenDTO;
import com.example.demo.object.dto.login.RegisterDTO;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 账号接口：登录、注册、刷新令牌。
 * 学生数据由 StudentController 负责，这里只管登录态。
 */
@Validated
@Tag(name = "账号", description = "登录、注册、刷新令牌")
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class
UserController {
    /** access 有效期：2 小时 */
    private static final long ACCESS_TTL = 2 * 3600L;
    /** refresh 有效期：7 天 */
    private static final long REFRESH_TTL = 7 * 24 * 3600L;
    private final UserService userService;


    @Operation(summary = "登录")
    @SecurityRequirements// 无鉴权认证
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        User user = userService.loginByPassword(dto.getUserName(), dto.getPassword());
        Map<String, Object> data = issueTokens(user);
        log.info("用户登录成功 userId={} role={}", user.getId(), user.getRole());
        return Result.ok("登录成功", data);
    }

    @Operation(summary = "注册学生账号")
    @SecurityRequirements
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.okMessage("注册成功");
    }

    @Operation(summary = "刷新 access token")
    @SecurityRequirements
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
        return Result.ok("刷新成功", data);
    }


    @Operation(summary = "发送登录验证码")
    @SecurityRequirements
    @PostMapping("/code")
    public Result<String> sendCode(
            @NotBlank(message = "手机号不能为空") @Phone @RequestParam("phone") String phone) {
        String code = userService.sendCode(phone);
        return Result.ok("验证码已发送", code);   // 生产环境不要把 code 返回出去
    }

    @Operation(summary = "验证码登录")
    @SecurityRequirements
    @PostMapping("/login/code")
    public Result<Map<String, Object>> loginByCode(@Valid @RequestBody CodeLoginDTO dto) {
        User user = userService.loginByCode(dto.getPhone(), dto.getCode());
        return Result.ok("登录成功", issueTokens(user));
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto,
                                       HttpServletRequest request) {
        Long userId = Long.valueOf(request.getAttribute("userId").toString());
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.okMessage("密码修改成功");
    }


    /**
     * 根据用户信息，生成 access token 和 refresh token
     */
    private Map<String, Object> issueTokens(User user) {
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
        return data;
    }
}
