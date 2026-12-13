package com.uday.secondbrain.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import java.util.Arrays;

/**
 * CORS for the separately hosted frontend (Vercel, or a local dev server).
 * Origins come from app.cors.allowed-origins so production is not hardcoded.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String[] allowedOriginPatterns;
    private final boolean readOnly;
    private final ReadOnlyDemoInterceptor readOnlyDemoInterceptor;

    public WebConfig(
            @Value("${app.cors.allowed-origins:http://localhost:5173}") String allowedOrigins,
            @Value("${app.demo.read-only:true}") boolean readOnly,
            ReadOnlyDemoInterceptor readOnlyDemoInterceptor) {
        this.readOnly = readOnly;
        this.readOnlyDemoInterceptor = readOnlyDemoInterceptor;
        this.allowedOriginPatterns = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(readOnlyDemoInterceptor);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] allowedMethods = readOnly
                ? new String[] {"GET", "HEAD", "OPTIONS"}
                : new String[] {"GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"};

        registry.addMapping("/**")
                .allowedOriginPatterns(allowedOriginPatterns)
                .allowedMethods(allowedMethods)
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
