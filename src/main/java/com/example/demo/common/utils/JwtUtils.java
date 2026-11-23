package com.example.demo.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Calendar;
import java.util.Map;

public class JwtUtils {
    /*
    * 生成token header.payload.signature
    * */

    /** 签名密钥，生成与验证必须一致 */
    private static final String SECRET = "%#^DSHNBH23#$@J";

    public static String getToken(Map<String, String> map) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, 90);//90天
        //创建JWTBuilder对象
        JWTCreator.Builder builder = JWT.create();
        //payload
        map.forEach((k,v)->{
            builder.withClaim(k, v);
        });
        //sign
        String token = builder.withExpiresAt(calendar.getTime())//指定令牌的过期时间
                .sign(Algorithm.HMAC256(SECRET));
        return token;
    }

    /*
    * 验证token合法性
    *
    * */

    public static DecodedJWT JwtVerify(String token){
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        return decodedJWT;
    }

    /*
    * 获取token信息
    * */
    public static DecodedJWT getTokenInfo(String token){
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET)).build().verify(token);
        return decodedJWT;

    }

}
