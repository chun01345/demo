package com.example.demo.config;

import com.example.demo.common.interceptors.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.file.Paths;


@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new JwtInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")//配置拦截路径
                .excludePathPatterns(
                        "/api/v1/users/login", "/api/v1/users/register", "/api/v1/users/refresh",
                        "/api/v1/users/code", "/api/v1/users/login/code",//验证码登录
                        "/uploads/**",//排除上传文件
                        "/cors-test.html", "/favicon.ico",//排除跨域测试文件
                        "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error");//排除swagger
    }

    // 处理跨域请求：开发环境放行本机任意端口（Vite/Live Server 换端口不用改代码）
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "Authorization", "token")
                .allowCredentials(true)
                .maxAge(3600);// 预检结果缓存时间，单位秒
    }

    /**
     * 把上传目录映射成可访问的静态资源地址：/uploads/xxx.png → D:/uploads/demo/xxx.png
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Paths.get(uploadDir).toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }


    // 配置API路径前缀：/api/v1
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api/v1", c ->
                c.isAnnotationPresent(RestController.class)
                        && c.getPackageName().startsWith("com.example.demo.controller"));
    }
}
