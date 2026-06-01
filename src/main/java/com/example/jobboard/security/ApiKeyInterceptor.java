package com.example.jobboard.security;

import com.example.jobboard.dto.ErrorResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiKeyInterceptor implements HandlerInterceptor {

    private static final String API_KEY_HEADER = "X-API-Key";

    @Value("${app.api-key}")
    private String validApiKey;

    private final ObjectMapper objectMapper =
        new ObjectMapper().registerModule(new JavaTimeModule());

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String uri = request.getRequestURI();

        // Pass through H2 console and Swagger without key
        if (uri.startsWith("/h2-console") ||
            uri.startsWith("/swagger-ui") ||
            uri.startsWith("/api-docs") ||
            uri.startsWith("/v3/api-docs")) {
            return true;
        }

        String key = request.getHeader(API_KEY_HEADER);

        if (key == null || key.isBlank()) {
            sendError(response,
                "Missing X-API-Key header. Include: X-API-Key: demo-key-2026");
            return false;
        }

        if (!validApiKey.equals(key)) {
            sendError(response, "Invalid API key.");
            return false;
        }

        return true;
    }

    private void sendError(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(
            objectMapper.writeValueAsString(
                new ErrorResponseDTO(401, "Unauthorized", message)));
    }
}
