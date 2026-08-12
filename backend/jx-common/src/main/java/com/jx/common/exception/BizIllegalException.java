package com.jx.common.exception;

public class BizIllegalException extends CommonException {
    public BizIllegalException(String message) {
        super(500, message);
    }

    public BizIllegalException(int code, String message) {
        super(code, message);
    }

    public BizIllegalException(String message, Throwable cause) {
        super(500, message);
        this.initCause(cause);
    }
}
