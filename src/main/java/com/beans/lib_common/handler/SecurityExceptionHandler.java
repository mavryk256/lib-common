package com.beans.lib_common.handler;

import com.beans.lib_common.constant.ErrorCode;
import com.beans.lib_common.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

@Slf4j
@Configuration
public class SecurityExceptionHandler
        implements AccessDeniedHandler, AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        log.warn("AccessDenied: {}", ex.getMessage());
        String errorCode = "AUTH_" + ErrorCode.FORBIDDEN;
        writeResponse(response, HttpStatus.FORBIDDEN, errorCode, "You are not allowed to access this resource");
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        log.warn("Unauthorized: {}", ex.getMessage());
        String errorCode = "AUTH_" + ErrorCode.AUTHORIZATION;
        writeResponse(response, HttpStatus.UNAUTHORIZED, errorCode, "Unauthorized");
    }

    private void writeResponse(HttpServletResponse response, HttpStatus status,
                               String errorCode, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json;charset=UTF-8");
        ApiResponse<?> body = ApiResponse.error(errorCode, message);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}