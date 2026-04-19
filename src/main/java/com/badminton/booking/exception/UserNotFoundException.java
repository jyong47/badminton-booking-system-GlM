package com.badminton.booking.exception;

import java.util.UUID;

/**
 * Exception thrown when a user is not found
 */
public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(UUID userId) {
        super("User", userId);
    }

    public UserNotFoundException(String email) {
        super("User", "email: " + email);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}