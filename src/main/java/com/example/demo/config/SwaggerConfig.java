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
 * 1. 注册名为 token 的请求头认证方案，Swagger UI 右上角出现 Authorize 按钮；
 * 2. 用 OperationCustomizer 给所有接口自动加“需要 token”，
 * 标了 @SecurityRequirements 的接口（登录/注册/刷新）自动跳过。
 */
@Configuration
public class SwaggerConfig {

    private static final String TOKEN = "token";

    @Bean
    public OpenAPI swaggerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("绘蓝杯项目")
                        .description("Spring Boot + MyBatis 学生选课管理接口文档")
                        .version("v1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(TOKEN, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name(TOKEN)
                                .description("登录接口返回的 accessToken，直接填值即可（不需要 Bearer 前缀）")));
    }

    /**
     * 默认所有接口都要 token；方法上标了 @SecurityRequirements 的除外。
     */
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
