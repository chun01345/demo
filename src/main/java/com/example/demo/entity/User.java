package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(exclude = "password")
public class User {
    private Long id;
    private String username;

    /** 密码哈希：不序列化给前端，日志也不打 */
    @JsonIgnore
    private String password;

    private String role;
    private Long studentId;
    private Integer status;

}
