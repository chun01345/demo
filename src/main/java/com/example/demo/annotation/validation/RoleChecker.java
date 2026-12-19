package com.example.demo.annotation.validation;

import com.example.demo.annotation.Role;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

import java.util.Arrays;

/**
 * 角色权限判断：方法上的 @Role 优先，没有再看类上的。
 */
@Component
public class RoleChecker {
    public boolean isAllowed(HandlerMethod handlerMethod, String currentRole) {
        Role role = handlerMethod.getMethodAnnotation(Role.class);
        if (role == null) {//获取注解中的字段
            role = handlerMethod.getBeanType().getAnnotation(Role.class);
        }
        if (role == null) {//说明没有 @Role 注解
            return true;
        }
        if (currentRole == null) {
            return false;
        }
        for (String allowedRole : role.value()) {
            if (currentRole.equals(allowedRole)) {
                return true;
            }
        }
        return false;
    }
}
