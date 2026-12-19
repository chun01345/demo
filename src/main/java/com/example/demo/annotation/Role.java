package com.example.demo.annotation;


import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})//使用范围
@Retention(RetentionPolicy.RUNTIME)//在什么时候有效
public @interface Role {
    String[] value();
}


//@interface表明是注解类型