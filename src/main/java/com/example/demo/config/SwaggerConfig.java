package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI swaggerOpenAPI() {
        return new OpenAPI().info(
                new Info()
                        .title("绘蓝杯项目")
                        .description("demo for 绘蓝杯项目")
                        .version("v1.0.0"));
    }
}
