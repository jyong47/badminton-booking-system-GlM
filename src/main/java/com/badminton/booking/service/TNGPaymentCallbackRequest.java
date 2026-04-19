package com.badminton.booking.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Request DTO for TNG payment callback
 */
@Data
public class TNGPaymentCallbackRequest {

    @JsonProperty("payment_reference")
    private String paymentReference;

    @JsonProperty("transaction_id")
    private String transactionId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("amount")
    private java.math.BigDecimal amount;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("completed_at")
    private LocalDateTime completedAt;

    @JsonProperty("error_message")
    private String errorMessage;

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

    @JsonProperty("signature")
    private String signature;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    /**
     * Check if callback indicates success
     */
    public boolean isSuccess() {
        return "COMPLETED".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status);
    }

    /**
     * Check if callback indicates failure
     */
    public boolean isFailure() {
        return "FAILED".equalsIgnoreCase(status) || "CANCELLED".equalsIgnoreCase(status);
    }

    /**
     * Check if callback indicates pending
     */
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status) || "PROCESSING".equalsIgnoreCase(status);
    }

    /**
     * Get error message (default to generic message if null)
     */
    public String getErrorMessage() {
        if (errorMessage != null && !errorMessage.isEmpty()) {
            return errorMessage;
        }
        return "Payment failed";
    }
}