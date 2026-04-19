package com.badminton.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for payment details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private UUID id;
    private UUID bookingId;
    private String bookingReference;
    private String paymentReference;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String paymentMethod;
    private String paymentUrl;
    private LocalDateTime createdAt;
    private LocalDateTime paymentCompletedAt;
    private LocalDateTime paymentCallbackReceivedAt;

    // Refund Information
    private BigDecimal refundAmount;
    private String refundReference;
    private LocalDateTime refundedAt;

    // Error Information
    private String failureReason;

    // Additional Metadata
    private Map<String, Object> metadata;

    // Calculated Fields
    private Boolean isCompleted;
    private Boolean isFailed;
    private Boolean isRefunded;
    private Boolean isPending;
    private Boolean isProcessing;
    private Long paymentDurationMinutes;
    private Boolean isExpired;

    /**
     * Get the status display text
     */
    public String getStatusDisplay() {
        return switch (status) {
            case "PENDING" -> "Pending";
            case "PROCESSING" -> "Processing";
            case "COMPLETED" -> "Completed";
            case "FAILED" -> "Failed";
            case "REFUNDED" -> "Refunded";
            default -> status;
        };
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
     * Get the amount with currency
     */
    public String getAmountWithCurrency() {
        return currency != null && amount != null ? currency + " " + amount : "Amount not available";
    }

    /**
     * Check if payment is successful
     */
    public boolean isSuccessful() {
        return "COMPLETED".equals(status) || "REFUNDED".equals(status);
    }

    /**
     * Check if payment is terminal (no further state changes)
     */
    public boolean isTerminal() {
        return isCompleted || isFailed || isRefunded;
    }

    /**
     * Check if payment has a refund
     */
    public boolean hasRefund() {
        return refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Check if refund is full refund
     */
    public boolean isFullRefund() {
        return hasRefund() && amount != null && refundAmount.compareTo(amount) == 0;
    }

    /**
     * Check if refund is partial refund
     */
    public boolean isPartialRefund() {
        return hasRefund() && amount != null && refundAmount.compareTo(amount) < 0;
    }

    /**
     * Get refund status display
     */
    public String getRefundStatusDisplay() {
        if (!hasRefund()) {
            return "No refund";
        }
        if (isFullRefund()) {
            return "Full Refund";
        }
        return "Partial Refund";
    }

    /**
     * Get the refund amount with currency
     */
    public String getRefundAmountWithCurrency() {
        if (refundAmount != null && currency != null) {
            return currency + " " + refundAmount;
        }
        return "No refund";
    }
}