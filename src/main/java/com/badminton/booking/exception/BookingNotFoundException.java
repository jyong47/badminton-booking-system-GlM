package com.badminton.booking.exception;

import java.util.UUID;

/**
 * Exception thrown when a booking is not found
 */
public class BookingNotFoundException extends ResourceNotFoundException {

    public BookingNotFoundException(UUID bookingId) {
        super("Booking", bookingId);
    }

    public BookingNotFoundException(String bookingReference) {
        super("Booking", "reference: " + bookingReference);
    }

    public BookingNotFoundException(String message) {
        super(message);
    }
}