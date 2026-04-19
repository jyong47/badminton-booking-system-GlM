package com.badminton.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for court details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtResponse {

    private UUID id;
    private String name;
    private String courtType;
    private String surfaceType;
    private Map<String, Object> amenities;
    private BigDecimal hourlyPriceWeekday;
    private BigDecimal hourlyPriceWeekend;
    private Boolean isActive;

    // Venue Information
    private UUID venueId;
    private String venueName;
    private String venueAddress;
    private String venueCity;
    private String venueState;
    private String venuePostalCode;
    private String venuePhoneNumber;
    private String venueEmail;
    private LocalTime venueOpeningTime;
    private LocalTime venueClosingTime;
    private Double venueLatitude;
    private Double venueLongitude;

    // Distance from search location (if applicable)
    private Double distanceKm;

    /**
     * Get the full court display name
     */
    public String getDisplayName() {
        if (venueName != null && name != null) {
            return venueName + " - " + name;
        }
        return name != null ? name : "Unknown Court";
    }

    /**
     * Get the venue full address
     */
    public String getVenueFullAddress() {
        StringBuilder address = new StringBuilder();
        if (venueAddress != null) {
            address.append(venueAddress);
        }
        if (venuePostalCode != null) {
            if (address.length() > 0) address.append(", ");
            address.append(venuePostalCode);
        }
        if (venueCity != null) {
            if (address.length() > 0) address.append(", ");
            address.append(venueCity);
        }
        if (venueState != null) {
            if (address.length() > 0) address.append(", ");
            address.append(venueState);
        }
        return address.toString();
    }

    /**
     * Get the venue operating hours as formatted string
     */
    public String getVenueOperatingHours() {
        if (venueOpeningTime != null && venueClosingTime != null) {
            return venueOpeningTime + " - " + venueClosingTime;
        }
        return "Not available";
    }

    /**
     * Check if court has a specific amenity
     */
    public boolean hasAmenity(String amenityName) {
        return amenities != null && Boolean.TRUE.equals(amenities.get(amenityName));
    }

    /**
     * Get the price range as formatted string
     */
    public String getPriceRange() {
        if (hourlyPriceWeekday != null && hourlyPriceWeekend != null) {
            return "RM" + hourlyPriceWeekday + " (weekday) - RM" + hourlyPriceWeekend + " (weekend)";
        }
        return "Price not available";
    }

    /**
     * Get the court type display text
     */
    public String getCourtTypeDisplay() {
        if (courtType == null) return "Not specified";
        return switch (courtType.toLowerCase()) {
            case "indoor" -> "Indoor";
            case "outdoor" -> "Outdoor";
            case "air-conditioned" -> "Air-Conditioned";
            default -> courtType;
        };
    }

    /**
     * Get the surface type display text
     */
    public String getSurfaceTypeDisplay() {
        if (surfaceType == null) return "Not specified";
        return switch (surfaceType.toLowerCase()) {
            case "synthetic" -> "Synthetic";
            case "wood" -> "Wood";
            case "concrete" -> "Concrete";
            default -> surfaceType;
        };
    }

    /**
     * Create a minimal court response (for lists)
     */
    public static CourtResponse minimal(UUID id, String name, String venueName,
                                       BigDecimal weekdayPrice, BigDecimal weekendPrice) {
        return CourtResponse.builder()
                .id(id)
                .name(name)
                .venueName(venueName)
                .hourlyPriceWeekday(weekdayPrice)
                .hourlyPriceWeekend(weekendPrice)
                .build();
    }
}