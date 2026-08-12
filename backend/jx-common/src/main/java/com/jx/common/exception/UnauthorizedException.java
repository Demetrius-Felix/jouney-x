package com.jx.common.exception;

public class UnauthorizedException extends CommonException {
    public UnauthorizedException(String message) {
        super(401, message);
    }
}
