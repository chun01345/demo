package com.example.demo;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.common.utils.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Calendar;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SpringJwtTest {

    /**
     * 签名密钥，生成与验证必须一致
     */
    private static final String SECRET = "%#^DSHNBHJ";
    @Autowired
    private JwtUtils jwtUtils;


    @Test//生成令牌
    public void testJwt() {
        HashMap<String, Object> hashMap = new HashMap<>();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, 90);
        String token = JWT.create()
                .withHeader(hashMap)//header
                .withClaim("userId", 21)//payload
                .withClaim("userName", "zhangsan")//只能同时放一个
                .withExpiresAt(calendar.getTime())//指定令牌的过期时间
                .sign(Algorithm.HMAC256(SECRET));//签名
        System.out.println(token);
    }

    @Test//验证令牌
    public void testJwtVerify() {
        // 1. println 输出的 token 末尾带换行，粘进字符串字面量后是一个真正的 0x0A，
        //    验签解码时报 "Illegal base64 character a"（a 就是十六进制 0x0a）；
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, 90);
        String token = JWT.create()
                .withClaim("userId", 21)
                .withClaim("userName", "zhangsan")
                .withExpiresAt(calendar.getTime())
                .sign(Algorithm.HMAC256(SECRET));

        //创建验证对象并验签
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        assertEquals(21, decodedJWT.getClaim("userId").asInt());
        assertEquals("zhangsan", decodedJWT.getClaim("userName").asString());
        System.out.println(decodedJWT.getClaim("userId").asInt());
        System.out.println(decodedJWT.getClaim("userName").asString());
    }
}