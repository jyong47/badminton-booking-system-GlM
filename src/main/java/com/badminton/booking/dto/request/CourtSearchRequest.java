package com.badminton.booking.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request DTO for searching courts
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtSearchRequest {

    /**
     * Search by postal code
     */
    private String postalCode;

    /**
     * Search by city
     */
    private String city;

    /**
     * Search by geographic location (latitude)
     */
    @Min(-90)
    @Max(90)
    private Double latitude;

    /**
     * Search by geographic location (longitude)
     */
    @Min(-180)
    @Max(180)
    private Double longitude;

    /**
     * Search radius in kilometers (used with lat/lng)
     */
    @Min(0.1)
    @Max(50.0)
    private Double radiusKm = 5.0;

    /**
     * Filter by specific date for availability
     */
    private LocalDate date;

    /**
     * Filter by start time
     */
    private LocalTime startTime;

    /**
     * Filter by end time
     */
    private LocalTime endTime;

    /**
     * Filter by court type (indoor, outdoor, air-conditioned)
     */
    private String courtType;

    /**
     * Filter by surface type (synthetic, wood, concrete)
     */
    private String surfaceType;

    /**
     * Minimum price per hour
     */
    @Min(0)
    private Double minPrice;

    /**
     * Maximum price per hour
     */
    @Min(0)
    private Double maxPrice;

    /**
     * Search term for venue or court name
     */
    private String searchTerm;

    /**
     * Page number (0-based)
     */
    @Min(0)
    private Integer page = 0;

    /**
     * Page size
     */
    @Min(1)
    @Max(100)
    private Integer size = 20;

    /**
     * Sort field (name, price, distance)
     */
    private String sortBy = "name";

    /**
     * Sort direction (asc, desc)
     */
    private String sortDirection = "asc";
}