package com.badminton.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Booking entity representing a court reservation
 */
@Entity
@Table(name = "bookings", indexes = {
    @Index(name = "idx_bookings_user_id", columnList = "user_id"),
    @Index(name = "idx_bookings_court_id", columnList = "court_id"),
    @Index(name = "idx_bookings_date", columnList = "booking_date"),
    @Index(name = "idx_bookings_status", columnList = "status"),
    @Index(name = "idx_bookings_reference", columnList = "booking_reference"),
    @Index(name = "idx_bookings_date_status", columnList = "booking_date, status"),
    @Index(name = "idx_bookings_user_date_status", columnList = "user_id, booking_date, status"),
    @Index(name = "idx_bookings_court_date_time", columnList = "court_id, booking_date, start_time, end_time"),
    @Index(name = "idx_bookings_created_at", columnList = "created_at")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_no_duplicate_booking",
                     columnNames = {"court_id", "booking_date", "start_time", "end_time"},
                     name = "idx_no_duplicate_booking")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private java.util.UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_booking_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "court_id", nullable = false, foreignKey = @ForeignKey(name = "fk_booking_court"))
    private Court court;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "is_weekend", nullable = false)
    private Boolean isWeekend;

    @Column(name = "cancellation_fee", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal cancellationFee = BigDecimal.ZERO;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 20)
    private String bookingReference;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Booking Status Constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PENDING_PAYMENT = "PENDING_PAYMENT";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    /**
     * Check if booking is pending (initial state)
     */
    public boolean isPending() {
        return STATUS_PENDING.equals(status);
    }

    /**
     * Check if booking is pending payment
     */
    public boolean isPendingPayment() {
        return STATUS_PENDING_PAYMENT.equals(status);
    }

    /**
     * Check if booking is confirmed
     */
    public boolean isConfirmed() {
        return STATUS_CONFIRMED.equals(status);
    }

    /**
     * Check if booking is cancelled
     */
    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(status);
    }

    /**
     * Check if booking is completed
     */
    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    /**
     * Check if booking is failed
     */
    public boolean isFailed() {
        return STATUS_FAILED.equals(status);
    }

    /**
     * Check if booking can be cancelled
     */
    public boolean canBeCancelled() {
        return isConfirmed();
    }

    /**
     * Get the booking duration in hours
     */
    public long getDurationHours() {
        return java.time.Duration.between(startTime, endTime).toHours();
    }

    /**
     * Get the booking duration in minutes
     */
    public long getDurationMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }

    /**
     * Get the refund amount if cancelled
     */
    public BigDecimal getRefundAmount() {
        if (!isCancelled()) {
            return BigDecimal.ZERO;
        }
        return totalPrice.subtract(cancellationFee);
    }

    /**
     * Check if cancellation has a fee
     */
    public boolean hasCancellationFee() {
        return cancellationFee != null && cancellationFee.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get the booking datetime for comparison
     */
    public LocalDateTime getBookingDateTime() {
        return LocalDateTime.of(bookingDate, startTime);
    }

    /**
     * Check if booking time has passed
     */
    public boolean isPastBooking() {
        return LocalDateTime.now().isAfter(getBookingDateTime());
    }

    /**
     * Check if booking is in the future
     */
    public boolean isFutureBooking() {
        return LocalDateTime.now().isBefore(getBookingDateTime());
    }

    /**
     * Get hours until booking
     */
    public long getHoursUntilBooking() {
        return java.time.Duration.between(LocalDateTime.now(), getBookingDateTime()).toHours();
    }

    /**
     * Get the full court name for display
     */
    public String getCourtDisplayName() {
        if (court != null) {
            return court.getFullName();
        }
        return "Unknown Court";
    }

    /**
     * Get the venue name
     */
    public String getVenueName() {
        if (court != null && court.getVenue() != null) {
            return court.getVenue().getName();
        }
        return "Unknown Venue";
    }

    /**
     * Get the venue address
     */
    public String getVenueAddress() {
        if (court != null && court.getVenue() != null) {
            return court.getVenue().getAddress();
        }
        return "Unknown Address";
    }

    /**
     * Validate booking time is within operating hours (8AM - 10PM)
     */
    public boolean isValidBookingTime() {
        LocalTime openTime = LocalTime.of(8, 0);
        LocalTime closeTime = LocalTime.of(22, 0);
        return !startTime.isBefore(openTime) && !endTime.isAfter(closeTime);
    }

    /**
     * Validate booking duration is valid
     */
    public boolean isValidDuration() {
        return endTime.isAfter(startTime);
    }

    /**
     * Mark booking as pending payment
     */
    public void markAsPendingPayment() {
        this.status = STATUS_PENDING_PAYMENT;
    }

    /**
     * Confirm the booking
     */
    public void confirm() {
        this.status = STATUS_CONFIRMED;
    }

    /**
     * Cancel the booking with fee
     */
    public void cancel(String reason, BigDecimal fee) {
        this.status = STATUS_CANCELLED;
        this.cancellationReason = reason;
        this.cancellationFee = fee;
        this.cancelledAt = LocalDateTime.now();
    }

    /**
     * Mark booking as completed
     */
    public void complete() {
        this.status = STATUS_COMPLETED;
    }

    /**
     * Mark booking as failed
     */
    public void fail() {
        this.status = STATUS_FAILED;
    }

    // Standard getters for Lombok @Data replacement
    public java.util.UUID getId() { return id; }
    public User getUser() { return user; }
    public Court getCourt() { return court; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getStatus() { return status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public Boolean getIsWeekend() { return isWeekend; }
    public BigDecimal getCancellationFee() { return cancellationFee; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public String getCancellationReason() { return cancellationReason; }
    public String getBookingReference() { return bookingReference; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Standard setters for Lombok @Data replacement
    public void setId(java.util.UUID id) { this.id = id; }
    public void setUser(User user) { this.user = user; }
    public void setCourt(Court court) { this.court = court; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public void setStatus(String status) { this.status = status; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public void setIsWeekend(Boolean isWeekend) { this.isWeekend = isWeekend; }
    public void setCancellationFee(BigDecimal cancellationFee) { this.cancellationFee = cancellationFee; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}