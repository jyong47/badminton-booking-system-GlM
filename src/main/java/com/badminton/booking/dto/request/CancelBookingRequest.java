package com.badminton.booking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for cancelling a booking
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelBookingRequest {

    /**
     * Reason for cancellation
     */
    @NotBlank(message = "Cancellation reason is required")
    private String reason;

    /**
     * Additional notes about cancellation
     */
    private String notes;
}