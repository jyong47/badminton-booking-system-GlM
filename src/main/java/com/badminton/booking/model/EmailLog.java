package com.badminton.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * EmailLog entity representing an audit trail for sent emails
 */
@Entity
@Table(name = "email_logs", indexes = {
    @Index(name = "idx_email_logs_recipient", columnList = "recipient_email"),
    @Index(name = "idx_email_logs_status", columnList = "status"),
    @Index(name = "idx_email_logs_booking_id", columnList = "booking_id"),
    @Index(name = "idx_email_logs_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "recipient_email", nullable = false, length = 255)
    private String recipientEmail;

    @Column(name = "subject", nullable = false, length = 500)
    private String subject;

    @Column(name = "template_name", length = 100)
    private String templateName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", foreignKey = @ForeignKey(name = "fk_email_booking"))
    private Booking booking;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Email Status Constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SENT = "SENT";
    public static final String STATUS_FAILED = "FAILED";

    // Email Template Constants
    public static final String TEMPLATE_BOOKING_CONFIRMATION = "booking-confirmation";
    public static final String TEMPLATE_BOOKING_CANCELLATION = "booking-cancellation";
    public static final String TEMPLATE_PAYMENT_FAILED = "payment-failed";
    public static final String TEMPLATE_BOOKING_REMINDER = "booking-reminder";

    /**
     * Check if email is pending
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    /**
     * Check if email is sent
     */
    public boolean isSent() {
        return STATUS_SENT.equals(status);
    }

    /**
     * Check if email failed
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    /**
     * Check if email can be retried
     */
    public boolean canRetry() {
        return isFailed() && retryCount < 3;
    }

    /**
     * Increment retry count
     */
    public void incrementRetryCount() {
        this.retryCount++;
    }

    /**
     * Mark email as sent
     */
    public void markAsSent() {
        this.status = STATUS_SENT;
        this.sentAt = LocalDateTime.now();
    }

    /**
     * Mark email as failed
     */
    public void markAsFailed(String errorMessage) {
        this.status = STATUS_FAILED;
        this.errorMessage = errorMessage;
    }

    /**
     * Check if email is for booking confirmation
     */
    public boolean isBookingConfirmation() {
        return TEMPLATE_BOOKING_CONFIRMATION.equals(templateName);
    }

    /**
     * Check if email is for booking cancellation
     */
    public boolean isBookingCancellation() {
        return TEMPLATE_BOOKING_CANCELLATION.equals(templateName);
    }

    /**
     * Check if email is for payment failure
     */
    public boolean isPaymentFailed() {
        return TEMPLATE_PAYMENT_FAILED.equals(templateName);
    }

    /**
     * Get the time since email was created
     */
    public long getMinutesSinceCreation() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
    }

    /**
     * Get the booking reference if available
     */
    public String getBookingReference() {
        if (booking != null) {
            return booking.getBookingReference();
        }
        return null;
    }
}