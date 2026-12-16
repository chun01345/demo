package com.example.demo.config;

import com.example.demo.common.interceptors.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.file.Paths;


@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")//配置拦截路径
                .excludePathPatterns(
                        "/api/v1/users/login", "/api/v1/users/register", "/api/v1/users/refresh",
                        "/api/v1/users/code", "/api/v1/users/login/code",//验证码登录
                        "/uploads/**",//排除上传文件
                        "/cors-test.html", "/favicon.ico",//排除跨域测试文件
                        "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error","/doc.html", "/swagger-resources/**", "/webjars/**");//排除swagger
    }

    // 处理跨域请求：开发环境放行本机任意端口（Vite/Live Server 换端口不用改代码）
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")// 允许的源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")// 允许的HTTP方法
                .allowedHeaders("Content-Type", "Authorization")// 允许的HTTP头
                .allowCredentials(true)// 允许发送Cookie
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
    //之后的访问路径为/api/v1/users/login
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api/v1", c ->
                c.isAnnotationPresent(RestController.class)// 只对@RestController注解的类生效
                        && c.getPackageName().startsWith("com.example.demo.controller"));//只对controller包下的类生效
    }
}
