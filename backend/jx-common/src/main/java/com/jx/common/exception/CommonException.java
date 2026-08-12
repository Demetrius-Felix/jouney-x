package com.jx.common.exception;

public class CommonException extends RuntimeException {
    private final int code;

    public CommonException(String message) {
        this(500, message);
    }

    public CommonException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
