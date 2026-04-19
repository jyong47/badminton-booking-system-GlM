package com.badminton.booking.dto.response;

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
     * Get the payment method display text
     */
    public String getPaymentMethodDisplay() {
        if (paymentMethod == null) return "Not specified";
        return switch (paymentMethod) {
            case "TNG_EWALLET" -> "Touch 'n Go eWallet";
            case "CREDIT_CARD" -> "Credit Card";
            case "DEBIT_CARD" -> "Debit Card";
            case "ONLINE_BANKING" -> "Online Banking";
            default -> paymentMethod;
        };
    }

    /**
     * Check if payment URL is available
     */
    public boolean hasPaymentUrl() {
        return paymentUrl != null && !paymentUrl.isBlank();
    }

    /**
     * Get the expiry time display
     */
    public String getExpiresAtDisplay() {
        if (expiresAt != null) {
            return "Payment expires at " + expiresAt;
        }
        return "Payment expiration time not available";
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

    /**
     * Check if payment is about to expire (less than 5 minutes)
     */
    public boolean isAboutToExpire() {
        Long remaining = getRemainingSeconds();
        return remaining != null && remaining > 0 && remaining < 300; // 5 minutes
    }
}