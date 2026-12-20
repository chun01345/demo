package com.example.demo.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.example.demo.annotation.Phone;
import com.example.demo.entity.Student;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.UserMapper;
import com.example.demo.object.converter.StudentandCourseConverter;
import com.example.demo.object.dto.login.RegisterDTO;
import com.example.demo.service.StudentService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /** 账号状态：0 禁用 */
    private static final int STATUS_DISABLED = 0;

    private static final String CODE_KEY = "login:code:";
    private static final String LIMIT_KEY = "login:limit:";
    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final Duration LIMIT_TTL = Duration.ofSeconds(60);
    private static final String FAIL_KEY = "login:code:fail:";
    private static final int MAX_FAIL = 5;
    private static final Duration FAIL_TTL = Duration.ofMinutes(10);


    private final UserMapper userMapper;
    private final StudentService studentService;
    private final StringRedisTemplate redis;

    @Override
    public User loginByPassword(String userName, String password) {
        User user = userMapper.findByUsername(userName);
        // 用户不存在、被禁用、密码错误，统一提示，避免被枚举账号
        if (user == null
                || Integer.valueOf(STATUS_DISABLED).equals(user.getStatus())
                || !BCrypt.checkpw(password, user.getPassword())) {
            log.warn("登录失败 userName={}", userName);
            throw BusinessException.param("用户名或密码错误");
        }
        return user;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw BusinessException.param("账号不存在");
        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw BusinessException.param("原密码错误");
        }
        if (BCrypt.checkpw(newPassword, user.getPassword())) {
            throw BusinessException.param("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, BCrypt.hashpw(newPassword, BCrypt.gensalt()));
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 1. 先建学生（学生表不存密码）
        Student student = StudentandCourseConverter.toEntity(dto);
        if (!studentService.register(student)) {
            throw BusinessException.param("学生信息保存失败");
        }
        // 2. 再建账号：登录名 = 学号，密码BCrypt加密
        User user = new User();
        user.setUsername(dto.getStudentSno());
        user.setPassword(BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt()));
        user.setRole("STUDENT");
        user.setStudentId(student.getStudentId());
        user.setStatus(1);//1:正常 0:禁用
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw BusinessException.param("账号已存在");
        }
        log.info("注册成功 userName={} studentId={}", user.getUsername(), student.getStudentId());
    }


    @Override
    public String sendCode(@Phone String phone) {
        // 1. 60 秒内只能发一次
        Boolean first = redis.opsForValue()
                .setIfAbsent(LIMIT_KEY + phone, "1", LIMIT_TTL);
        if (Boolean.FALSE.equals(first)) {
            throw BusinessException.param("发送太频繁，请 1 分钟后再试");
        }

        // 2. 生成 6 位数字，存 5 分钟
        String code = RandomUtil.randomNumbers(6);
        redis.opsForValue().set(CODE_KEY + phone, code, CODE_TTL);
        log.info("验证码已生成 phone={} code={}", phone, code);
        // 演示环境直接把验证码返回给前端；生产环境应调用短信服务商，不要把 code 返回
        return code;
    }

    @Override
    public User loginByCode(String phone, String code) {
        String failKey = FAIL_KEY + phone;

        String fail = redis.opsForValue().get(failKey);
        if (fail != null && Integer.parseInt(fail) >= MAX_FAIL) {
            throw BusinessException.param("验证码错误次数过多，请 10 分钟后再试");
        }

        String key = CODE_KEY + phone;
        String saved = redis.opsForValue().get(key);
        if (saved == null) {
            throw BusinessException.param("验证码已过期，请重新获取");
        }
        if (!saved.equals(code)) {
            Long times = redis.opsForValue().increment(failKey); // 增加失败次数
            if (times != null && times == 1L) {
                redis.expire(failKey, FAIL_TTL);   // 第一次失败才设过期
            }
            throw BusinessException.param("验证码错误");
        }

        // 用完立即删除，保证一次性
        redis.delete(key);

        User user = userMapper.findByPhone(phone);
        if (user == null) {
            throw BusinessException.param("该手机号未注册");
        }
        if (Integer.valueOf(STATUS_DISABLED).equals(user.getStatus())) {
            throw BusinessException.param("账号已被禁用");
        }
        return user;
    }
}
