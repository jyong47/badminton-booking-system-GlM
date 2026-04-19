package com.badminton.booking.exception;

/**
 * Exception thrown when attempting an invalid operation on a booking with wrong status
 */
public class InvalidBookingStatusException extends BaseException {

    public InvalidBookingStatusException(String currentStatus, String expectedStatus, String operation) {
        super(String.format("Cannot %s booking with status '%s'. Expected status: '%s'",
                operation, currentStatus, expectedStatus),
              "INVALID_BOOKING_STATUS",
              400);
    }

    public InvalidBookingStatusException(String message) {
        super(message, "INVALID_BOOKING_STATUS", 400);
    }

    public InvalidBookingStatusException(String message, Throwable cause) {
        super(message, cause, "INVALID_BOOKING_STATUS", 400);
    }
}