package com.studyroom.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

/**
 * Web MVC 配置类
 * 配置跨域访问、文件上传路径映射、登录拦截器等
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 登录拦截器 */
    @Autowired
    private LoginInterceptor loginInterceptor;

    /** 文件上传路径，从配置文件中读取 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 配置跨域访问
     * 允许前端开发服务器(localhost:5175)的跨域请求
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5080")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 配置静态资源映射
     * 将/uploads/**路径映射到物理文件存储目录，实现文件访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }

    /**
     * 配置登录拦截器
     * 拦截所有/api/**请求，排除登录、注册和文件访问路径
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/resetPassword",
                        "/uploads/**"
                );
    }
}
