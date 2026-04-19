package com.badminton.booking.exception;

import java.util.UUID;

/**
 * Exception thrown when a court is not found
 */
public class CourtNotFoundException extends ResourceNotFoundException {

    public CourtNotFoundException(UUID courtId) {
        super("Court", courtId);
    }

    public CourtNotFoundException(String courtName) {
        super("Court", courtName);
    }

    public CourtNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}