package com.badminton.booking.exception;

import java.util.UUID;

/**
 * Exception thrown when a payment is not found
 */
public class PaymentNotFoundException extends ResourceNotFoundException {

    public PaymentNotFoundException(UUID paymentId) {
        super("Payment", paymentId);
    }

    public PaymentNotFoundException(String paymentReference) {
        super("Payment", "reference: " + paymentReference);
    }

    public PaymentNotFoundException(String message) {
        super(message);
    }
}