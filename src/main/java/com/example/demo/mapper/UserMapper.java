package com.example.demo.mapper;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    User findByUsername(@Param("username") String username);

    int insert(User user);

    User findByPhone(@Param("phone") String phone);

    User findById(@Param("id") Long id);

    int updatePassword(@Param("id") Long id, @Param("password") String password);
}
