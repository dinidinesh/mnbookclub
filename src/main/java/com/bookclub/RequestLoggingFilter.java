package com.bookclub.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println(">>> Incoming Request: " + request.getMethod() + " " + request.getRequestURI());
        System.out.println("    Origin: " + request.getHeader("Origin"));
        System.out.println("    Content-Type: " + request.getHeader("Content-Type"));

        filterChain.doFilter(request, response);
    }
}
