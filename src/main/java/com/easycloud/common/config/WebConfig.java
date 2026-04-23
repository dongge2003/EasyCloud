package com.easycloud.common.config;

import com.easycloud.common.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 中文注释：添加您的 JwtInterceptor 拦截器
        registry.addInterceptor(jwtInterceptor)
                // 中文注释：指定要拦截的所有路径 (/** 代表所有)
                .addPathPatterns("/**")
                // 中文注释：排除掉不需要认证的路径 (例如登录和注册接口)
                .excludePathPatterns(
                        "/test/hello",
                        "/api/user/login",    // 假设您的登录接口是这个路径
                        "/api/user/register",  // 假设您的注册接口是这个路径
                        "/api/user/sendCode",
                        "/api/user/forget",
                        "/api/user/captcha",
                        "/api/share/checkPassword",
                        "/api/share/get",
                        "/api/preview/**",

                        // Knife4j/Swagger UI 页面
                        "/doc.html",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        // OpenAPI JSON
                        "/v3/api-docs/**",
                        "/v3/api-docs",
                        // swagger 资源
                        "/swagger-resources/**",
                        "/configuration/ui",
                        "/configuration/security"


                        // 如果您有其他公开接口，例如验证码，也需要排除
                );

    }
}
