package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.object.dto.login.RegisterDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 账号服务测试：登录与注册。@Transactional 保证测试数据回滚。
 */
@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    @DisplayName("登录成功：返回账号与角色")
    void loginOk() {
        User user = userService.loginByPassword("2024001", "123456");
        assertNotNull(user);
        assertEquals("STUDENT", user.getRole());
        assertEquals(1L, user.getStudentId());
    }

    @Test
    @DisplayName("登录失败：密码错误抛业务异常")
    void loginWrongPassword() {
        assertThrows(BusinessException.class,
                () -> userService.loginByPassword("2024001", "wrong"));
    }

    @Test
    @DisplayName("修改密码：原密码正确时，新密码可以登录")
    void changePasswordOk() {
        User user = userService.loginByPassword("2024001", "123456");
        userService.changePassword(user.getId(), "123456", "newPass123");

        User changed = userService.loginByPassword("2024001", "newPass123");
        assertNotNull(changed);
        assertThrows(BusinessException.class,
                () -> userService.loginByPassword("2024001", "123456"));
    }

    @Test
    @DisplayName("修改密码：原密码错误抛业务异常")
    void changePasswordWrongOld() {
        User user = userService.loginByPassword("2024001", "123456");
        assertThrows(BusinessException.class,
                () -> userService.changePassword(user.getId(), "wrong", "newPass123"));
    }

    @Test
    @DisplayName("修改密码：新密码不能与原密码相同")
    void changePasswordSameAsOld() {
        User user = userService.loginByPassword("2024001", "123456");
        assertThrows(BusinessException.class,
                () -> userService.changePassword(user.getId(), "123456", "123456"));
    }

    @Test
    @DisplayName("注册后可以用新账号登录")
    void registerThenLogin() {
        RegisterDTO dto = new RegisterDTO();
        dto.setStudentSno("TEST888");
        dto.setPassword("abc123");
        dto.setStudentName("注册测试");
        dto.setStudentAge(20);
        dto.setStudentMajor("软件工程");
        dto.setStudentTelephone("13800138000");
        userService.register(dto);

        User user = userService.loginByPassword("TEST888", "abc123");
        assertNotNull(user.getStudentId(), "账号应关联到新建的学生");
        assertEquals("STUDENT", user.getRole());
    }
}
