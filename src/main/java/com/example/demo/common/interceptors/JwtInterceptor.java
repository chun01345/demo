package com.example.demo.common.interceptors;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.example.demo.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import com.example.demo.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class JwtInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String token = resolveToken(request);
        try {
            JwtUtils.JwtVerify(token);
            return true;
        } catch (TokenExpiredException e) {
            log.warn("token 已过期");
            return reject(response, "token 已过期");
        } catch (SignatureVerificationException | AlgorithmMismatchException e) {
            log.warn("token 校验失败: {}", e.getMessage());
            return reject(response, "token 无效");
        } catch (Exception e) {
            log.warn("未携带或无法解析 token: {}", e.getMessage());
            return reject(response, "未登录或 token 无效");
        }
    }
    private boolean reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new ObjectMapper().writeValueAsString(
                Result.fail(401, message)));
        return false;
    }

    /**
     * 解析请求里的 token：
     * 1. Authorization: Bearer <token>（标准写法，大小写不敏感）
     * 2. token: <token>（兼容旧前端）
     * 3. ?token=xxx（兜底，方便浏览器直接调试）
     */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return header.substring(7).trim();
        }
        String token = request.getHeader("token");
        if (token == null || token.isBlank()) {
            token = request.getParameter("token");
        }
        return token;
    }
}
