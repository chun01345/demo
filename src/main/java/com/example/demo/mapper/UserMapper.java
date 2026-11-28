package com.example.demo.mapper;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User findByUsername(@Param("username") String username);

    int insert(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    User findByPhone(@Param("phone") String phone);
}
