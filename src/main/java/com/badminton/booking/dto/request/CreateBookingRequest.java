package com.badminton.booking.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Request DTO for creating a new booking
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequest {

    /**
     * Court ID to book
     */
    @NotNull(message = "Court ID is required")
    private UUID courtId;

    /**
     * Booking date (must be in future)
     */
    @NotNull(message = "Booking date is required")
    @Future(message = "Booking date must be in the future")
    private LocalDate bookingDate;

    /**
     * Start time of booking
     */
    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    /**
     * End time of booking
     */
    @NotNull(message = "End time is required")
    private LocalTime endTime;

    /**
     * Additional notes or requirements
     */
    private String notes;

    /**
     * Validate booking time is within operating hours (8AM - 10PM)
     */
    public boolean isValidBookingTime() {
        LocalTime openTime = LocalTime.of(8, 0);
        LocalTime closeTime = LocalTime.of(22, 0);
        return !startTime.isBefore(openTime) && !endTime.isAfter(closeTime);
    }

    /**
     * Validate booking duration is positive
     */
    public boolean isValidDuration() {
        return endTime.isAfter(startTime);
    }

    /**
     * Validate booking date is within 2 weeks advance booking limit
     */
    public boolean isWithinAdvanceBookingLimit() {
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusWeeks(2);
        return !bookingDate.isAfter(maxDate);
    }

    /**
     * Get booking duration in hours
     */
    public long getDurationHours() {
        return java.time.Duration.between(startTime, endTime).toHours();
    }

    /**
     * Get booking duration in minutes
     */
    public long getDurationMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }
}