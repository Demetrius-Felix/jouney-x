package com.jx.common.exception;

public class BadRequestException extends CommonException {
    public BadRequestException(String message) {
        super(400, message);
    }
}
