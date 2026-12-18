package com.queuewise.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * SHARED CONFIG (No Security Setup):
 * Allows React (http://localhost:5173) and Swagger UI to call ALL backend routes:
 *  - Dev 1 & Dev 3 workflow routes: /api/**
 *  - Dev 2 CRUD routes: /service/**, /counter/**, /serviceedge/**, /tokenreadiness/**
 *  - Dev 3 CRUD routes: /tokens/**, /token-events/**, /service-sequences/**, /wait-predictions/**
 *  - Dev 4 CRUD routes: /customer/**, /notification/**, /feedback/**, /analytics/**
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
