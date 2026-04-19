package com.badminton.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for booking details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private UUID id;
    private String bookingReference;
    private UUID userId;
    private String userEmail;
    private String userName;

    // Court Information
    private UUID courtId;
    private String courtName;
    private String courtType;
    private String surfaceType;
    private Map<String, Object> amenities;

    // Venue Information
    private UUID venueId;
    private String venueName;
    private String venueAddress;
    private String venuePhoneNumber;

    // Booking Details
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private BigDecimal totalPrice;
    private Boolean isWeekend;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Cancellation Information
    private BigDecimal cancellationFee;
    private LocalDateTime cancelledAt;
    private String cancellationReason;

    // Payment Information
    private UUID paymentId;
    private String paymentReference;
    private String paymentStatus;
    private String paymentMethod;
    private String paymentUrl;

    // Calculated Fields
    private Long durationHours;
    private Long durationMinutes;
    private Boolean canBeCancelled;
    private Boolean isPastBooking;
    private Long hoursUntilBooking;
    private BigDecimal refundAmount;

    /**
     * Create a minimal booking response (for lists)
     */
    public static BookingResponse minimal(UUID id, String bookingReference, LocalDate bookingDate,
                                         LocalTime startTime, LocalTime endTime, String status,
                                         String courtName, String venueName, BigDecimal totalPrice) {
        return BookingResponse.builder()
                .id(id)
                .bookingReference(bookingReference)
                .bookingDate(bookingDate)
                .startTime(startTime)
                .endTime(endTime)
                .status(status)
                .courtName(courtName)
                .venueName(venueName)
                .totalPrice(totalPrice)
                .build();
    }

    /**
     * Get the full court display name
     */
    public String getCourtDisplayName() {
        if (venueName != null && courtName != null) {
            return venueName + " - " + courtName;
        }
        return courtName != null ? courtName : "Unknown Court";
    }

    /**
     * Get the booking duration as a formatted string
     */
    public String getDurationFormatted() {
        if (durationHours != null && durationMinutes != null) {
            if (durationHours > 0 && durationMinutes % 60 > 0) {
                return durationHours + "h " + (durationMinutes % 60) + "m";
            } else if (durationHours > 0) {
                return durationHours + "h";
            } else {
                return durationMinutes + "m";
            }
        }
        return "Unknown duration";
    }

    /**
     * Check if booking is confirmed
     */
    public boolean isConfirmed() {
        return "CONFIRMED".equals(status);
    }

    /**
     * Check if booking is cancelled
     */
    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }

    /**
     * Check if booking is pending payment
     */
    public boolean isPendingPayment() {
        return "PENDING_PAYMENT".equals(status);
    }

    /**
     * Get the status display text
     */
    public String getStatusDisplay() {
        return switch (status) {
            case "PENDING" -> "Pending";
            case "PENDING_PAYMENT" -> "Pending Payment";
            case "CONFIRMED" -> "Confirmed";
            case "CANCELLED" -> "Cancelled";
            case "COMPLETED" -> "Completed";
            case "FAILED" -> "Failed";
            default -> status;
        };
    }
}