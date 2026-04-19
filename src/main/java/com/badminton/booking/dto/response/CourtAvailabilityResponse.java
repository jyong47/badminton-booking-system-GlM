package com.badminton.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for court availability
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtAvailabilityResponse {

    private UUID courtId;
    private String courtName;
    private String courtType;
    private String surfaceType;

    // Venue Information
    private UUID venueId;
    private String venueName;
    private String venueAddress;

    // Availability Information
    private LocalDate date;
    private Map<LocalTime, Boolean> availableSlots; // time -> isAvailable
    private LocalTime openingTime;
    private LocalTime closingTime;

    // Pricing Information
    private BigDecimal hourlyPrice;
    private Boolean isWeekend;
    private BigDecimal totalPriceForDuration;

    // Available Time Slots
    private Integer totalSlots;
    private Integer availableSlotsCount;
    private Integer bookedSlotsCount;

    /**
     * Get the full court display name
     */
    public String getDisplayName() {
        if (venueName != null && courtName != null) {
            return venueName + " - " + courtName;
        }
        return courtName != null ? courtName : "Unknown Court";
    }

    /**
     * Check if a specific time slot is available
     */
    public boolean isSlotAvailable(LocalTime time) {
        return availableSlots != null && Boolean.TRUE.equals(availableSlots.get(time));
    }

    /**
     * Get the next available time slot
     */
    public LocalTime getNextAvailableSlot() {
        if (availableSlots == null) return null;
        return availableSlots.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    /**
     * Get all available time slots as a list
     */
    public java.util.List<LocalTime> getAvailableTimeList() {
        if (availableSlots == null) return java.util.Collections.emptyList();
        return availableSlots.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    /**
     * Get all booked time slots as a list
     */
    public java.util.List<LocalTime> getBookedTimeList() {
        if (availableSlots == null) return java.util.Collections.emptyList();
        return availableSlots.entrySet().stream()
                .filter(entry -> !entry.getValue())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    /**
     * Check if any slots are available
     */
    public boolean hasAvailableSlots() {
        return availableSlotsCount != null && availableSlotsCount > 0;
    }

    /**
     * Get availability percentage
     */
    public double getAvailabilityPercentage() {
        if (totalSlots == null || totalSlots == 0) return 0.0;
        return (double) availableSlotsCount / totalSlots * 100;
    }

    /**
     * Get the price per hour for the given date
     */
    public String getPricePerHourDisplay() {
        if (hourlyPrice != null) {
            return "RM" + hourlyPrice + "/hour";
        }
        return "Price not available";
    }

    /**
     * Check if the date is a weekend
     */
    public String getDayTypeDisplay() {
        if (isWeekend == null) return "Unknown";
        return isWeekend ? "Weekend" : "Weekday";
    }

    /**
     * Get the operating hours as formatted string
     */
    public String getOperatingHours() {
        if (openingTime != null && closingTime != null) {
            return openingTime + " - " + closingTime;
        }
        return "Not available";
    }

    /**
     * Calculate total price for a duration (in hours)
     */
    public BigDecimal calculatePriceForHours(int hours) {
        if (hourlyPrice != null && hours > 0) {
            return hourlyPrice.multiply(new BigDecimal(hours));
        }
        return BigDecimal.ZERO;
    }

    /**
     * Get availability status summary
     */
    public String getAvailabilityStatus() {
        if (!hasAvailableSlots()) {
            return "Fully Booked";
        } else if (getAvailabilityPercentage() > 75) {
            return "Good Availability";
        } else if (getAvailabilityPercentage() > 25) {
            return "Limited Availability";
        } else {
            return "Almost Full";
        }
    }
}