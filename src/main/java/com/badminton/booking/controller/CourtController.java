package com.badminton.booking.controller;

import com.badminton.booking.dto.request.CourtSearchRequest;
import com.badminton.booking.dto.response.CourtAvailabilityResponse;
import com.badminton.booking.dto.response.CourtResponse;
import com.badminton.booking.exception.ResourceNotFoundException;
import com.badminton.booking.model.Court;
import com.badminton.booking.model.Venue;
import com.badminton.booking.repository.CourtRepository;
import com.badminton.booking.repository.VenueRepository;
import com.badminton.booking.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST controller for court operations
 */
@RestController
@RequestMapping("/api/v1/courts")
@RequiredArgsConstructor
@Slf4j
public class CourtController {

    private final CourtRepository courtRepository;
    private final VenueRepository venueRepository;
    private final AvailabilityService availabilityService;

    /**
     * Search courts by location, postal code, or other criteria
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchCourts(@Valid CourtSearchRequest request) {
        log.info("Searching courts: PostalCode={}, City={}, CourtType={}",
                request.getPostalCode(), request.getCity(), request.getCourtType());

        List<Court> courts;

        // Search based on provided criteria
        if (request.getPostalCode() != null && !request.getPostalCode().isEmpty()) {
            courts = courtRepository.findByVenueIdAndIsActiveTrue(
                    UUID.randomUUID() // Placeholder, will be filtered
            );
            // Filter by postal code in venue
            courts = courts.stream()
                    .filter(court -> court.getVenue() != null &&
                                   request.getPostalCode().equals(court.getVenue().getPostalCode()))
                    .collect(Collectors.toList());
        } else if (request.getCity() != null && !request.getCity().isEmpty()) {
            courts = courtRepository.findByVenueIdAndIsActiveTrue(
                    UUID.randomUUID() // Placeholder
            );
            // Filter by city in venue
            courts = courts.stream()
                    .filter(court -> court.getVenue() != null &&
                                   request.getCity().equalsIgnoreCase(court.getVenue().getCity()))
                    .collect(Collectors.toList());
        } else if (request.getCourtType() != null && !request.getCourtType().isEmpty()) {
            courts = courtRepository.findByCourtTypeAndIsActiveTrue(request.getCourtType());
        } else {
            courts = courtRepository.findByIsActiveTrue();
        }

        // Apply additional filters
        if (request.getSurfaceType() != null && !request.getSurfaceType().isEmpty()) {
            courts = courts.stream()
                    .filter(court -> request.getSurfaceType().equals(court.getSurfaceType()))
                    .collect(Collectors.toList());
        }

        if (request.getMinPrice() != null) {
            courts = courts.stream()
                    .filter(court -> court.getHourlyPriceWeekday().compareTo(
                            java.math.BigDecimal.valueOf(request.getMinPrice())) >= 0)
                    .collect(Collectors.toList());
        }

        if (request.getMaxPrice() != null) {
            courts = courts.stream()
                    .filter(court -> court.getHourlyPriceWeekday().compareTo(
                            java.math.BigDecimal.valueOf(request.getMaxPrice())) <= 0)
                    .collect(Collectors.toList());
        }

        if (request.getSearchTerm() != null && !request.getSearchTerm().isEmpty()) {
            String searchTerm = request.getSearchTerm().toLowerCase();
            courts = courts.stream()
                    .filter(court ->
                            (court.getName() != null && court.getName().toLowerCase().contains(searchTerm)) ||
                            (court.getVenue() != null &&
                             court.getVenue().getName() != null &&
                             court.getVenue().getName().toLowerCase().contains(searchTerm)))
                    .collect(Collectors.toList());
        }

        // Convert to response DTOs
        List<CourtResponse> courtResponses = courts.stream()
                .map(this::buildCourtResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "courts", courtResponses,
                "total", courtResponses.size(),
                "page", request.getPage(),
                "size", request.getSize()
        ));
    }

    /**
     * Get court availability for a specific date
     */
    @GetMapping("/{courtId}/availability")
    public ResponseEntity<CourtAvailabilityResponse> getCourtAvailability(
            @PathVariable UUID courtId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("Getting court availability: CourtId={}, Date={}", courtId, date);

        // Validate court exists
        Court court = courtRepository.findByIdAndIsActiveTrue(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court", courtId));

        // Get availability
        Map<LocalTime, Boolean> availability = availabilityService.getAvailability(courtId, date);

        // Build response
        CourtAvailabilityResponse response = CourtAvailabilityResponse.builder()
                .courtId(court.getId())
                .courtName(court.getName())
                .courtType(court.getCourtType())
                .surfaceType(court.getSurfaceType())
                .venueId(court.getVenue() != null ? court.getVenue().getId() : null)
                .venueName(court.getVenue() != null ? court.getVenue().getName() : null)
                .venueAddress(court.getVenue() != null ? court.getVenue().getAddress() : null)
                .date(date)
                .availableSlots(availability)
                .openingTime(LocalTime.of(8, 0))
                .closingTime(LocalTime.of(22, 0))
                .hourlyPrice(com.badminton.booking.util.PriceCalculator.getHourlyPrice(
                        court.getHourlyPriceWeekday(),
                        court.getHourlyPriceWeekend(),
                        date
                ))
                .isWeekend(com.badminton.booking.util.DateUtil.isWeekendPricing(date))
                .totalSlots(availability.size())
                .availableSlotsCount((int) availability.values().stream().filter(Boolean::booleanValue).count())
                .bookedSlotsCount((int) availability.values().stream().filter(v -> !v).count())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get court details by ID
     */
    @GetMapping("/{courtId}")
    public ResponseEntity<CourtResponse> getCourtById(@PathVariable UUID courtId) {
        log.info("Getting court details: CourtId={}", courtId);

        Court court = courtRepository.findByIdAndIsActiveTrue(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court", courtId));

        CourtResponse response = buildCourtResponse(court);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all courts in a venue
     */
    @GetMapping
    public ResponseEntity<List<CourtResponse>> getCourtsByVenue(
            @RequestParam UUID venueId) {
        log.info("Getting courts for venue: VenueId={}", venueId);

        List<Court> courts = courtRepository.findByVenueIdAndIsActiveTrue(venueId);

        List<CourtResponse> responses = courts.stream()
                .map(this::buildCourtResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * Get court availability statistics
     */
    @GetMapping("/{courtId}/availability/statistics")
    public ResponseEntity<Map<String, Object>> getAvailabilityStatistics(
            @PathVariable UUID courtId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("Getting availability statistics: CourtId={}, Date={}", courtId, date);

        // Validate court exists
        courtRepository.findByIdAndIsActiveTrue(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court", courtId));

        Map<String, Object> statistics = availabilityService.getAvailabilityStatistics(courtId, date);

        return ResponseEntity.ok(statistics);
    }

    /**
     * Build court response from entity
     */
    private CourtResponse buildCourtResponse(Court court) {
        CourtResponse.CourtResponseBuilder builder = CourtResponse.builder()
                .id(court.getId())
                .name(court.getName())
                .courtType(court.getCourtType())
                .surfaceType(court.getSurfaceType())
                .amenities(court.getAmenities())
                .hourlyPriceWeekday(court.getHourlyPriceWeekday())
                .hourlyPriceWeekend(court.getHourlyPriceWeekend())
                .isActive(court.isActive());

        // Add venue information
        if (court.getVenue() != null) {
            Venue venue = court.getVenue();
            builder.venueId(venue.getId())
                    .venueName(venue.getName())
                    .venueAddress(venue.getAddress())
                    .venueCity(venue.getCity())
                    .venueState(venue.getState())
                    .venuePostalCode(venue.getPostalCode())
                    .venuePhoneNumber(venue.getPhoneNumber())
                    .venueEmail(venue.getEmail())
                    .venueOpeningTime(venue.getOpeningTime())
                    .venueClosingTime(venue.getClosingTime())
                    .venueLatitude(venue.getLatitude())
                    .venueLongitude(venue.getLongitude());
        }

        return builder.build();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Court Service",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}