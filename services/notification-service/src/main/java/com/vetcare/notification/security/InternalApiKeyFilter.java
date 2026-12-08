package com.vetcare.notification.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

    @Value("${internal.api-key:}")
    private String expectedApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.startsWith("/actuator/health") || path.equals("/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        String actual = request.getHeader("X-Internal-Api-Key");
        if (expectedApiKey == null || expectedApiKey.isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Internal API key is not configured");
        } else if (actual == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing X-Internal-Api-Key");
        } else if (!expectedApiKey.equals(actual)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid X-Internal-Api-Key");
        } else {
            filterChain.doFilter(request, response);
        }
    }
}
