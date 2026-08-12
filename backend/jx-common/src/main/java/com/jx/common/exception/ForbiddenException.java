package com.jx.common.exception;

public class ForbiddenException extends CommonException {
    public ForbiddenException(String message) {
        super(403, message);
    }
}
