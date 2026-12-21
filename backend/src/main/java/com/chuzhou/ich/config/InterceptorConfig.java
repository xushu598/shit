package com.chuzhou.ich.config;

import com.chuzhou.ich.interceptor.AdminInterceptor;
import com.chuzhou.ich.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 拦截器注册配置
 */
@Configuration
@RequiredArgsConstructor
public class InterceptorConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录拦截：拦截所有 /api 请求，放行登录/注册/健康检查/文档/公开浏览接口
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/health",
                        // 非遗浏览与图谱公开访问（小程序首页无需登录）
                        "/api/heritage/**",
                        "/api/graph",
                        "/api/routes",
                        "/api/routes/*",
                        "/api/hotels",
                        "/api/hotels/*",
                        "/doc.html",
                        "/webjars/**",
                        "/v3/api-docs/**",
                        "/swagger-resources/**"
                );

        // 管理员拦截：仅拦截管理后台相关路径
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
    }
}
