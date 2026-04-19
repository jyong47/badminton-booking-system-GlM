package com.badminton.booking.exception;

/**
 * Exception thrown when attempting to book a resource that is already booked
 */
public class ResourceAlreadyBookedException extends BaseException {

    public ResourceAlreadyBookedException(String resourceName, Object identifier, String timeSlot) {
        super(String.format("%s with identifier %s is already booked for time slot: %s",
                resourceName, identifier, timeSlot),
              "RESOURCE_ALREADY_BOOKED",
              409);
    }

    public ResourceAlreadyBookedException(String message) {
        super(message, "RESOURCE_ALREADY_BOOKED", 409);
    }

    public ResourceAlreadyBookedException(String message, Throwable cause) {
        super(message, cause, "RESOURCE_ALREADY_BOOKED", 409);
    }
}