package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.object.dto.login.RegisterDTO;

/**
 * 账号相关业务：登录、注册。
 */
public interface UserService {

    /** 登录：校验用户名、密码、状态 */
    User loginByPassword(String userName, String password);

    /** 注册：同时创建学生与账号（同一事务） */
    void register(RegisterDTO dto);

    String sendCode(String phone);

    User loginByCode(String phone, String code);

    /** 修改当前登录用户的密码 */
    void changePassword(Long userId, String oldPassword, String newPassword);

}
