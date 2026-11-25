package com.example.demo.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

public class JwtUtils {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    /** 签名密钥，生成与验证必须一致 */
    private static final String SECRET = "%#^DSHNBH23#$@J";
    public static String getToken(Map<String, String> claims, String type, long ttlSeconds) {
        Instant now = Instant.now();
        return JWT.create()
                .withPayload(claims)//载荷记录携带数据
                .withClaim("type", type)//access/refresh
                .withJWTId(UUID.randomUUID().toString())//给令牌一个唯一标识
                .withIssuedAt(Date.from(now))//令牌签发时间
                .withExpiresAt(Date.from(now.plusSeconds(ttlSeconds)))//令牌过期时间
                .sign(Algorithm.HMAC256(SECRET));
    }

    /*
    * 校验token合法性
    * */
    //双token实现，只认access类型的token
    public static DecodedJWT verify(String token, String expectedType) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        if (!expectedType.equals(jwt.getClaim("type").asString())) {
            throw new JWTVerificationException("token 类型不匹配");
        }
        return jwt;
    }
    /*
    * 获取token信息
    * */
    public static DecodedJWT getTokenInfo(String token){
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        return decodedJWT;
    }















}
