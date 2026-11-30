package com.example.demo.common.interceptors;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.example.demo.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import com.example.demo.common.Result;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {
    private final StringRedisTemplate stringRedisTemplate;

    public JwtInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;// 允许跨域请求
        //忽略大小写
        String token = resolveToken(request);// 获取 token
        try {
            JwtUtils.verify(token, JwtUtils.TYPE_ACCESS);
            return true;
        } catch (TokenExpiredException e) {
            log.warn("token 校验失败 method={} uri={} reason={}",
                    request.getMethod(), request.getRequestURI(), e.getMessage());
            return reject(response, "token 已过期");
        } catch (SignatureVerificationException | AlgorithmMismatchException e) {
            log.warn("token 校验失败: {}", e.getMessage());
            return reject(response, "token 无效");
        } catch (JWTVerificationException e) {
            // 类型不匹配：拿 refresh 调业务接口
            log.warn("token 类型不正确: {}", e.getMessage());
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
        //获取请求头
        String header = request.getHeader("Authorization");
        //判断请求头是否为空，以及请求头是否以"Bearer "开头，如果是，则返回请求头中"Bearer "后的内容
        if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return header.substring(7).trim();//从"Bearer "后的内容中开始获取并且去空格
        }
        //获取请求头token
        String token = request.getHeader("token");
        //判断请求头token是否为空或仅包含空格，如果是，则从请求参数中获取token
        if (token == null || token.isBlank()) {
            token = request.getParameter("token");
        }
        return token;
    }
}
