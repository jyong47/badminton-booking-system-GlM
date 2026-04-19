package com.badminton.booking.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Request DTO for initiating payment
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitiateRequest {

    /**
     * Booking ID to pay for
     */
    @NotNull(message = "Booking ID is required")
    private UUID bookingId;

    /**
     * Payment method (default: TNG_EWALLET)
     */
    private String paymentMethod = "TNG_EWALLET";

    /**
     * Callback URL for payment completion
     */
    private String callbackUrl;

    /**
     * Return URL after payment completion
     */
    private String returnUrl;

    /**
     * Cancel URL if user cancels payment
     */
    private String cancelUrl;
}