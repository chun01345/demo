package com.example.demo.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.example.demo.common.Code;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.object.dto.RegisterDTO;
import com.example.demo.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    /** 账号状态：0 禁用 */
    private static final int STATUS_DISABLED = 0;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public User loginByPassword(String userName, String password) {
        User user = userMapper.findByUsername(userName);
        // 用户不存在、被禁用、密码错误，统一提示，避免被枚举账号
        if (user == null
                || Integer.valueOf(STATUS_DISABLED).equals(user.getStatus())
                || !BCrypt.checkpw(password, user.getPassword())) {
            log.warn("登录失败 userName={}", userName);
            throw new BusinessException(Code.QUERY_ERR, "用户名或密码错误");
        }
        return user;
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 1. 先建学生（学生表不存密码）
        Student student = new Student();
        student.setStudentSno(dto.getStudentSno());
        student.setStudentName(dto.getStudentName());
        student.setStudentAge(dto.getStudentAge());
        student.setStudentMajor(dto.getStudentMajor());
        student.setStudentEnrollDate(dto.getStudentEnrollDate());
        student.setStudentTelephone(dto.getStudentTelephone());
        try {
            studentMapper.register(student);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Code.SAVE_ERR, "学号已存在");
        }

        // 2. 再建账号：登录名 = 学号，密码 BCrypt 加密
        User user = new User();
        user.setUsername(dto.getStudentSno());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setRole("STUDENT");
        user.setStudentId(student.getStudentId());
        user.setStatus(1);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(Code.SAVE_ERR, "账号已存在");
        }
        log.info("注册成功 userName={} studentId={}", user.getUsername(), student.getStudentId());
    }
}
