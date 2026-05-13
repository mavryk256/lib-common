package com.beans.lib_common.exception;

import org.springframework.http.HttpStatus;

public class BadCredential extends BaseException{

    public BadCredential(String errorCode, String message) {
        super(HttpStatus.UNAUTHORIZED, errorCode, message);
    }
}
