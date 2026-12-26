package com.retailops.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;


@Component
public class ApiTokenFilter extends OncePerRequestFilter {
    private final byte[] expected;
    public ApiTokenFilter(@Value("${retailops.api-token}") String token) {
        if (!token.matches("[A-Za-z0-9_-]{32,128}")) {
            throw new IllegalArgumentException("Configure a random RETAILOPS_API_TOKEN of 32–128 URL-safe characters");
        }
        expected = token.getBytes(StandardCharsets.UTF_8);
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("GET".equals(request.getMethod()) && (path.equals("/api/health"))) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        String token = request.getHeader("X-Nightstar-Token");
        if (token != null && token.matches("[A-Za-z0-9_-]{32,128}") &&
                MessageDigest.isEqual(expected, token.getBytes(StandardCharsets.UTF_8))) {
            chain.doFilter(request, response);
            return;
        }
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
