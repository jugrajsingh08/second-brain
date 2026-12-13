package com.uday.secondbrain.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Blocks every state-changing HTTP method while the hosted demo is read-only.
 * The backend guard is authoritative; hiding controls in React is only UX.
 */
@Component
public class ReadOnlyDemoInterceptor implements HandlerInterceptor {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final boolean readOnly;

    public ReadOnlyDemoInterceptor(@Value("${app.demo.read-only:true}") boolean readOnly) {
        this.readOnly = readOnly;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        if (!readOnly || SAFE_METHODS.contains(request.getMethod())) {
            return true;
        }

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(
                "{\"message\":\"This public Second Brain demo is read-only. Create, update, and delete are disabled.\"}"
        );
        return false;
    }
}
