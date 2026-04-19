package com.badminton.booking.exception;

/**
 * Exception thrown when booking cancellation is not allowed
 */
public class CancellationNotAllowedException extends BaseException {

    public CancellationNotAllowedException(String reason) {
        super(String.format("Booking cancellation not allowed: %s", reason),
              "CANCELLATION_NOT_ALLOWED",
              400);
    }

    public CancellationNotAllowedException(long hoursUntilBooking) {
        super(String.format("Cancellations must be made at least 24 hours before booking. " +
                "Current booking is in %d hours.", hoursUntilBooking),
              "CANCELLATION_NOT_ALLOWED",
              400);
    }

    public CancellationNotAllowedException(String message, Throwable cause) {
        super(message, cause, "CANCELLATION_NOT_ALLOWED", 400);
    }
}