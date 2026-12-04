package com.aivle.bookapp.global.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;


@Slf4j
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID = "requestId";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put(REQUEST_ID, requestId);
        long start = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long took = System.currentTimeMillis() - start;
            int status = response.getStatus();
            String line = "[{}] {} {} -> status={} took={}ms";

            if (status >= 500) {
                log.error(line, requestId, request.getMethod(), request.getRequestURI(), status, took);
            } else if (status >= 400) {
                log.warn(line, requestId, request.getMethod(), request.getRequestURI(), status, took);
            } else {
                log.info(line, requestId, request.getMethod(), request.getRequestURI(), status, took);
            }
            MDC.remove(REQUEST_ID);
        }
    }
}
