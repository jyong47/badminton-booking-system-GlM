package com.badminton.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Payment entity representing a payment transaction for a booking
 */
@Entity
@Table(name = "payments", indexes = {
    @Index(name = "idx_payments_booking_id", columnList = "booking_id"),
    @Index(name = "idx_payments_reference", columnList = "payment_reference"),
    @Index(name = "idx_payments_status", columnList = "status"),
    @Index(name = "idx_payments_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, foreignKey = @ForeignKey(name = "fk_payment_booking"))
    private Booking booking;

    @Column(name = "payment_reference", nullable = false, unique = true, length = 100)
    private String paymentReference;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "MYR";

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "payment_method", length = 50)
    @Builder.Default
    private String paymentMethod = "TNG_EWALLET";

    @Column(name = "payment_url", columnDefinition = "TEXT")
    private String paymentUrl;

    @Column(name = "payment_callback_received_at")
    private LocalDateTime paymentCallbackReceivedAt;

    @Column(name = "payment_completed_at")
    private LocalDateTime paymentCompletedAt;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_reference", length = 100)
    private String refundReference;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "metadata", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Payment Status Constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_REFUNDED = "REFUNDED";

    // Payment Method Constants
    public static final String METHOD_TNG_EWALLET = "TNG_EWALLET";
    public static final String METHOD_CREDIT_CARD = "CREDIT_CARD";
    public static final String METHOD_DEBIT_CARD = "DEBIT_CARD";
    public static final String METHOD_ONLINE_BANKING = "ONLINE_BANKING";

    /**
     * Check if payment is pending
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    /**
     * Check if payment is processing
     */
    public boolean isProcessing() {
        return STATUS_PROCESSING.equals(status);
    }

    /**
     * Check if payment is completed
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    /**
     * Check if payment is failed
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    /**
     * Check if payment is refunded
     */
    public boolean isRefunded() {
        return STATUS_REFUNDED.equals(status);
    }

    /**
     * Check if payment is successful (completed or refunded)
     */
    public boolean isSuccessful() {
        return isCompleted() || isRefunded();
    }

    /**
     * Check if payment is terminal (no further state changes)
     */
    public boolean isTerminal() {
        return isCompleted() || isFailed() || isRefunded();
    }

    /**
     * Check if payment has a refund
     */
    public boolean hasRefund() {
        return refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get the refund amount
     */
    public BigDecimal getRefundAmount() {
        return refundAmount != null ? refundAmount : BigDecimal.ZERO;
    }

    /**
     * Check if refund is full refund
     */
    public boolean isFullRefund() {
        return hasRefund() && refundAmount.compareTo(amount) == 0;
    }

    /**
     * Check if refund is partial refund
     */
    public boolean isPartialRefund() {
        return hasRefund() && refundAmount.compareTo(amount) < 0;
    }

    /**
     * Get metadata value by key
     */
    public Object getMetadataValue(String key) {
        return metadata != null ? metadata.get(key) : null;
    }

    /**
     * Set metadata value
     */
    public void setMetadataValue(String key, Object value) {
        if (metadata == null) {
            metadata = Map.of();
        }
        metadata.put(key, value);
    }

    /**
     * Mark payment as processing
     */
    public void markAsProcessing(String paymentUrl) {
        this.status = STATUS_PROCESSING;
        this.paymentUrl = paymentUrl;
    }

    /**
     * Complete the payment
     */
    public void complete() {
        this.status = STATUS_COMPLETED;
        this.paymentCompletedAt = LocalDateTime.now();
    }

    /**
     * Mark payment as failed
     */
    public void fail(String reason) {
        this.status = STATUS_FAILED;
        this.failureReason = reason;
    }

    /**
     * Refund the payment
     */
    public void refund(BigDecimal refundAmount, String refundReference) {
        this.status = STATUS_REFUNDED;
        this.refundAmount = refundAmount;
        this.refundReference = refundReference;
        this.refundedAt = LocalDateTime.now();
    }

    /**
     * Record callback received
     */
    public void recordCallback() {
        this.paymentCallbackReceivedAt = LocalDateTime.now();
    }

    /**
     * Check if payment is via TNG eWallet
     */
    public boolean isTNGPayment() {
        return METHOD_TNG_EWALLET.equals(paymentMethod);
    }

    /**
     * Check if payment has expired (30 minutes from creation)
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(createdAt.plusMinutes(30));
    }

    /**
     * Get payment duration in minutes
     */
    public long getPaymentDurationMinutes() {
        if (paymentCompletedAt != null) {
            return java.time.Duration.between(createdAt, paymentCompletedAt).toMinutes();
        }
        return 0;
    }

    // Standard getters for Lombok @Data replacement
    public UUID getId() { return id; }
    public Booking getBooking() { return booking; }
    public UUID getBookingId() { return booking != null ? booking.getId() : null; }
    public String getPaymentReference() { return paymentReference; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentUrl() { return paymentUrl; }
    public LocalDateTime getPaymentCallbackReceivedAt() { return paymentCallbackReceivedAt; }
    public LocalDateTime getPaymentCompletedAt() { return paymentCompletedAt; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public String getRefundReference() { return refundReference; }
    public LocalDateTime getRefundedAt() { return refundedAt; }
    public String getFailureReason() { return failureReason; }
    public Map<String, Object> getMetadata() { return metadata; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Standard setters for Lombok @Data replacement
    public void setId(UUID id) { this.id = id; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }
    public void setPaymentCallbackReceivedAt(LocalDateTime paymentCallbackReceivedAt) { this.paymentCallbackReceivedAt = paymentCallbackReceivedAt; }
    public void setPaymentCompletedAt(LocalDateTime paymentCompletedAt) { this.paymentCompletedAt = paymentCompletedAt; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public void setRefundReference(String refundReference) { this.refundReference = refundReference; }
    public void setRefundedAt(LocalDateTime refundedAt) { this.refundedAt = refundedAt; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}