package com.badminton.booking.exception;

/**
 * Exception thrown when payment operations fail
 */
public class PaymentException extends BaseException {

    public PaymentException(String message) {
        super(message, "PAYMENT_ERROR", 400);
    }

    public PaymentException(String message, Throwable cause) {
        super(message, cause, "PAYMENT_ERROR", 400);
    }

    public PaymentException(String paymentReference, String reason) {
        super(String.format("Payment %s failed: %s", paymentReference, reason),
              "PAYMENT_ERROR",
              400);
    }
}