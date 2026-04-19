package com.badminton.booking.exception;

import lombok.Getter;

/**
 * Base exception class for all application exceptions
 */
@Getter
public abstract class BaseException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;

    protected BaseException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    protected BaseException(String message, Throwable cause, String errorCode, int httpStatus) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    /**
     * Get user-friendly error message
     */
    public String getUserMessage() {
        return getMessage();
    }
}