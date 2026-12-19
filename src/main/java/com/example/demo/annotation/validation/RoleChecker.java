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
        return currentRole != null//当前角色不为空
                && Arrays.stream(role.value()).anyMatch(currentRole::equals);
    }
}
