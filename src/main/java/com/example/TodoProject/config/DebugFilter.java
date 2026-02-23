package com.example.TodoProject.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class DebugFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        System.out.println(">>> REQUEST: " + req.getMethod() + " " + req.getRequestURI());
        System.out.println(">>> AUTH HEADER: " + req.getHeader("Authorization"));
        chain.doFilter(request, response);
    }
}