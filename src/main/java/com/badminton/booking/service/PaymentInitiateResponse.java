package com.badminton.booking.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for payment initiation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitiateResponse {

    private UUID paymentId;
    private UUID bookingId;
    private String bookingReference;
    private String paymentReference;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private String paymentUrl;
    private LocalDateTime expiresAt;
    private Integer expiresInSeconds;

    /**
     * Get the amount with currency
     */
    public String getAmountWithCurrency() {
        return currency != null && amount != null ? currency + " " + amount : "Amount not available";
    }

    /**
     * Check if payment is expired
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Get remaining seconds until expiration
     */
    public Long getRemainingSeconds() {
        if (expiresAt == null) return null;
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).getSeconds();
    }
}