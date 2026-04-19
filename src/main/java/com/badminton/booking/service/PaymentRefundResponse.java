package com.badminton.booking.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for payment refund
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRefundResponse {

    private UUID paymentId;
    private UUID bookingId;
    private BigDecimal refundAmount;
    private String refundReference;
    private LocalDateTime refundedAt;

    /**
     * Get the refund amount with currency
     */
    public String getRefundAmountWithCurrency() {
        return "MYR " + refundAmount;
    }

    /**
     * Check if refund is full
     */
    public boolean isFullRefund() {
        // This would need the original payment amount to determine
        // For now, just return false
        return false;
    }
}