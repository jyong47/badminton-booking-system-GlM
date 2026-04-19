package com.badminton.booking.exception;

/**
 * Exception thrown when user is not authorized to perform an operation
 */
public class UnauthorizedException extends BaseException {

    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED", 403);
    }

    public UnauthorizedException(String resource, String operation) {
        super(String.format("You are not authorized to %s this %s", operation, resource),
              "UNAUTHORIZED",
              403);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause, "UNAUTHORIZED", 403);
    }
}