package com.beans.lib_common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {
    private String status;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorCode;

    private String message;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;

    private Instant timestamp;

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status("success")
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }


    public static <T> ApiResponse<T> error(String errorCode, String message) {
        return ApiResponse.<T>builder()
                .status("fail")
                .errorCode(errorCode)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String errorCode, String message, T data) {
        return ApiResponse.<T>builder()
                .status("fail")
                .errorCode(errorCode)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }
}
