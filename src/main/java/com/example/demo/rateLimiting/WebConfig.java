package com.example.demo.rateLimiting;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Configuração do Spring MVC que liga o nosso interceptor de rate limiting
// nas rotas que a gente quer proteger.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RateLimitingInterceptor rateLimitingInterceptor;

    public WebConfig(RateLimitingInterceptor rateLimitingInterceptor) {
        this.rateLimitingInterceptor = rateLimitingInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // "/admin/**" cobre tanto o POST /admin/criar quanto o GET /admin.
        // O próprio interceptor decide, por método + caminho, qual limite aplicar.
        registry.addInterceptor(rateLimitingInterceptor)
                .addPathPatterns("/admin/**", "/auth/login");
    }

}