package com.example.demo.config;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置。
 * <p>
 * 1. 注册名为 bearerAuth 的 HTTP Bearer 认证方案；
 * 2. 用 OperationCustomizer 给受保护接口自动加“需要 bearerAuth”，
 * 标了 @SecurityRequirements 的接口（登录/注册/刷新）自动跳过。
 */
@Configuration
public class SwaggerConfig {

    private static final String TOKEN = "bearerAuth";

    @Bean
    public OpenAPI swaggerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("绘蓝杯项目")
                        .description("Spring Boot + MyBatis 学生选课管理接口文档")
                        .version("v1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(TOKEN, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)// HTTP 认证
                                .scheme("bearer")// Bearer 认证
                                .bearerFormat("JWT")// JWT 格式
                                .description("登录接口返回的 accessToken；只填 token 本身，Swagger 会自动添加 Bearer 前缀")));
    }

    // 除标了 @SecurityRequirements 的开放接口外，其余接口自动要求 bearerAuth
    @Bean
    public OperationCustomizer tokenSecurityCustomizer() {
        return (operation, handlerMethod) -> {
            if (!handlerMethod.hasMethodAnnotation(SecurityRequirements.class)) {
                operation.addSecurityItem(new SecurityRequirement().addList(TOKEN));
            }
            return operation;
        };
    }
}
