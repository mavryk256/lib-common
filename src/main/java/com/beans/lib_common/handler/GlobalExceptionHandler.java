package com.beans.lib_common.handler;

import com.beans.lib_common.constant.ErrorCode;
import com.beans.lib_common.dto.response.ApiResponse;
import com.beans.lib_common.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ApiResponse<?>> handleBaseException(BaseException ex) {
        log.error("BaseException: {}", ex.getMessage());
        return ResponseEntity
                .status(ex.getHttpStatus())
                .body(ApiResponse.error(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldErrors().get(0);
        String defaultMessage = fieldError.getDefaultMessage();

        String errorCode = "CMN_" + ErrorCode.INVALID_RESOURCE;
        String message = defaultMessage;
        if (defaultMessage != null && defaultMessage.contains("|")) {
            String[] parts = defaultMessage.split("\\|", 2);
            errorCode = parts[0];
            message = parts[1];
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errorCode, message));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials(BadCredentialsException ex) {
        log.error("BadCredentialsException: {}", ex.getMessage());
        String errorCode = "AUTH_" + ErrorCode.AUTHORIZATION;
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(errorCode, "Username or password is incorrect"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        log.error("AccessDeniedException: {}", ex.getMessage());
        String errorCode = "AUTH_" + ErrorCode.FORBIDDEN;
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(errorCode, "Access Denied"));
    }
    

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleServerErrorException(Exception ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof BaseException baseEx) {
                return ResponseEntity
                        .status(baseEx.getHttpStatus())
                        .body(ApiResponse.error(baseEx.getErrorCode(), baseEx.getMessage()));
            }
            cause = cause.getCause();
        }

        log.error("UnhandledException: {}", ex.getMessage(), ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR"));
    }
}
