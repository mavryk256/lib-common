package com.beans.lib_common.exception;

import org.springframework.http.HttpStatus;

public class BusinessException extends BaseException{

    public BusinessException(String errorCode, String message) {
        super(HttpStatus.BAD_REQUEST, errorCode, message);
    }
}
