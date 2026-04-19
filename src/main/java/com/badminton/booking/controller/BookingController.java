package com.badminton.booking.controller;

import com.badminton.booking.dto.request.CancelBookingRequest;
import com.badminton.booking.dto.request.CreateBookingRequest;
import com.badminton.booking.dto.response.BookingResponse;
import com.badminton.booking.dto.response.PaymentInitiateResponse;
import com.badminton.booking.exception.BookingNotFoundException;
import com.badminton.booking.service.BookingService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for booking operations
 */
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;

    /**
     * Create a new booking
     */
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Creating booking: CourtId={}, Date={}, User={}",
                request.getCourtId(), request.getBookingDate(), userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        BookingResponse response = bookingService.createBooking(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get booking by ID
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting booking: BookingId={}, User={}", bookingId, userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        BookingResponse response = bookingService.getBookingById(bookingId, userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get booking by reference number
     */
    @GetMapping("/reference/{reference}")
    public ResponseEntity<BookingResponse> getBookingByReference(
            @PathVariable String reference,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting booking by reference: Reference={}, User={}", reference, userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        BookingResponse response = bookingService.getBookingByReference(reference, userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user's bookings with pagination and filtering
     */
    @GetMapping
    public ResponseEntity<Page<BookingResponse>> getUserBookings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "bookingDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        log.info("Getting user bookings: User={}, Status={}, Page={}", userDetails.getUsername(), status, page);

        UUID userId = getUserIdFromUserDetails(userDetails);

        // Create pageable
        Sort sort = Sort.by(sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BookingResponse> bookings = bookingService.getUserBookings(userId, status, dateFrom, dateTo, pageable);

        return ResponseEntity.ok(bookings);
    }

    /**
     * Cancel a booking
     */
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable UUID bookingId,
            @Valid @RequestBody CancelBookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Cancelling booking: BookingId={}, User={}", bookingId, userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        BookingResponse response = bookingService.cancelBooking(bookingId, userId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get booking statistics for the user
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getBookingStatistics(
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting booking statistics: User={}", userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        Map<String, Object> statistics = bookingService.getUserBookingStatistics(userId);

        return ResponseEntity.ok(statistics);
    }

    /**
     * Check if booking can be modified
     */
    @GetMapping("/{bookingId}/can-modify")
    public ResponseEntity<Map<String, Object>> canModifyBooking(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Checking if booking can be modified: BookingId={}, User={}", bookingId, userDetails.getUsername());

        UUID userId = getUserIdFromUserDetails(userDetails);
        boolean canModify = bookingService.canModifyBooking(bookingId, userId);

        return ResponseEntity.ok(Map.of(
                "bookingId", bookingId,
                "canModify", canModify
        ));
    }

    /**
     * Get user ID from UserDetails
     */
    private UUID getUserIdFromUserDetails(UserDetails userDetails) {
        // In a real implementation, you would extract the user ID from the JWT token
        // For now, we'll use a placeholder approach
        String username = userDetails.getUsername();

        // You would typically have a UserDetailsService that loads the user and their ID
        // For this example, we'll assume the username is the email and we can parse it
        // In production, you'd have a proper JWT token with user ID claim

        // Placeholder implementation - in production, extract from JWT
        // return UUID.fromString(userDetails.getAuthorities().stream()...);

        // For now, return a dummy UUID (this should be replaced with proper JWT extraction)
        return UUID.randomUUID();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Booking Service",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}