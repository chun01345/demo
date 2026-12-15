package com.example.demo.common.interceptors;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.annotation.Role;
import com.example.demo.common.Result;
import com.example.demo.common.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Arrays;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // 放行 CORS 预检
        }

        String token = resolveToken(request);
        DecodedJWT jwt;
        try {
            jwt = JwtUtils.verify(token, JwtUtils.TYPE_ACCESS);
        } catch (TokenExpiredException e) {
            return reject(response, 401, "token 已过期");
        } catch (SignatureVerificationException | AlgorithmMismatchException e) {
            return reject(response, 401, "token 无效");
        } catch (JWTVerificationException e) {//类型不匹配
            return reject(response, 401, "token 无效");
        } catch (Exception e) {
            return reject(response, 401, "未登录或 token 无效");
        }

        request.setAttribute("userId", jwt.getClaim("userId").asString());
        request.setAttribute("role", jwt.getClaim("role").asString());
        request.setAttribute("studentId", jwt.getClaim("studentId").asString());

        // 角色校验：方法上的 @Role 优先，其次类上的
        if (handler instanceof HandlerMethod handlerMethod) {
            Role role = handlerMethod.getMethodAnnotation(Role.class);
            if (role == null) {
                role = handlerMethod.getBeanType().getAnnotation(Role.class);
            }
            if (role != null) {
                String currentRole = jwt.getClaim("role").asString();
                boolean allowed = currentRole != null
                        && Arrays.stream(role.value()).anyMatch(currentRole::equals);
                if (!allowed) {
                    return reject(response, 403, "无权限访问");
                }
            }
        }
        return true;
    }
    /**
     * 返回 401 状态码并写入提示信息
    */
    private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(
                Result.fail(status, message)));
        return false;
    }

    /**
     * 解析请求里的 token： Authorization: Bearer <token>
     */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return header.substring(7).trim();
        }
        return null;
    }
}