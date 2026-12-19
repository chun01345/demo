package com.example.demo.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

public class JwtUtils {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";
    private static final String SECRET = "%#^DSHNBH23#$@J";
    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);
    private static final JWTVerifier VERIFIER = JWT.require(ALGORITHM).build();

    public static String getToken(Map<String, String> claims, String type, long ttlSeconds) {
        Instant now = Instant.now();
        return JWT.create()
                .withPayload(claims)//载荷记录携带数据
                .withClaim("type", type)//access/refresh
                .withJWTId(UUID.randomUUID().toString())//给令牌一个唯一标识
                .withIssuedAt(Date.from(now))//令牌签发时间
                .withExpiresAt(Date.from(now.plusSeconds(ttlSeconds)))//令牌过期时间
                .sign(ALGORITHM);//签名
    }

    /*
    * 校验token合法性
    * */
    //双token实现，只认access类型的token
    //拦截器调用
    public static DecodedJWT verify(String token, String expectedType) {
        DecodedJWT jwt = VERIFIER.verify(token);
        if (!expectedType.equals(jwt.getClaim("type").asString())) {
            throw new JWTVerificationException("token 类型不匹配");
        }
        return jwt;
    }
}
