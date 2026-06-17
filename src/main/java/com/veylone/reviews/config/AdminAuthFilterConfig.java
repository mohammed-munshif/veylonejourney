package com.veylone.reviews.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class AdminAuthFilterConfig {

    @Value("${admin.password}")
    private String adminPassword;

    @Bean
    public FilterRegistrationBean<AdminAuthFilter> adminAuthFilterRegistration() {
        FilterRegistrationBean<AdminAuthFilter> bean = new FilterRegistrationBean<>(new AdminAuthFilter(adminPassword));
        bean.addUrlPatterns("/api/*");
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE + 1); // run right after the CORS filter
        return bean;
    }
}
