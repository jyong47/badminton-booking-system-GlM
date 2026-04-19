package com.badminton.booking.service;

import com.badminton.booking.dto.request.CancelBookingRequest;
import com.badminton.booking.dto.request.CreateBookingRequest;
import com.badminton.booking.dto.response.BookingResponse;
import com.badminton.booking.dto.response.PaymentInitiateResponse;
import com.badminton.booking.exception.*;
import com.badminton.booking.model.Booking;
import com.badminton.booking.model.Court;
import com.badminton.booking.model.User;
import com.badminton.booking.queue.producer.EmailQueueProducer;
import com.badminton.booking.queue.producer.PaymentQueueProducer;
import com.badminton.booking.repository.BookingRepository;
import com.badminton.booking.repository.CourtRepository;
import com.badminton.booking.repository.UserRepository;
import com.badminton.booking.util.DateUtil;
import com.badminton.booking.util.PriceCalculator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for handling booking operations with comprehensive business logic
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CourtRepository courtRepository;
    private final AvailabilityService availabilityService;
    private final PaymentService paymentService;
    private final EmailQueueProducer emailQueueProducer;

    /**
     * Create a new booking
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public BookingResponse createBooking(CreateBookingRequest request, UUID userId) {
        log.info("Creating booking: CourtId={}, Date={}, Time={}-{}, UserId={}",
                request.getCourtId(), request.getBookingDate(),
                request.getStartTime(), request.getEndTime(), userId);

        // 1. Validate request
        validateBookingRequest(request);

        // 2. Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is not active");
        }

        // 3. Get court
        Court court = courtRepository.findByIdAndIsActiveTrue(request.getCourtId())
                .orElseThrow(() -> new CourtNotFoundException(request.getCourtId()));

        // 4. Check venue is active
        if (court.getVenue() != null && !court.getVenue().isActive()) {
            throw new ResourceNotFoundException("Venue", court.getVenue().getId());
        }

        // 5. Check if date is within advance booking limit
        if (!request.isWithinAdvanceBookingLimit()) {
            throw new InvalidBookingStatusException("Bookings can only be made up to 2 weeks in advance");
        }

        // 6. Validate booking time is within operating hours
        if (!request.isValidBookingTime()) {
            throw new InvalidBookingStatusException("Booking time must be between 8:00 AM and 10:00 PM");
        }

        // 7. Validate booking duration is valid
        if (!request.isValidDuration()) {
            throw new InvalidBookingStatusException("End time must be after start time");
        }

        // 8. Check if booking time is at least 1 hour in advance
        LocalDateTime bookingDateTime = LocalDateTime.of(request.getBookingDate(), request.getStartTime());
        if (!DateUtil.isWithinMinimumAdvanceHours(bookingDateTime)) {
            throw new InvalidBookingStatusException("Bookings must be made at least 1 hour in advance");
        }

        // 9. Check availability and acquire distributed lock
        if (!availabilityService.checkAndLockAvailability(
                court.getId(), request.getBookingDate(),
                request.getStartTime(), request.getEndTime())) {
            throw new ResourceAlreadyBookedException(
                    "Court", court.getId(),
                    request.getBookingDate() + " " + request.getStartTime() + "-" + request.getEndTime()
            );
        }

        try {
            // 10. Calculate price
            boolean isWeekend = DateUtil.isWeekendPricing(request.getBookingDate());
            BigDecimal totalPrice = PriceCalculator.calculatePrice(
                    court.getHourlyPriceWeekday(),
                    court.getHourlyPriceWeekend(),
                    request.getBookingDate(),
                    request.getStartTime(),
                    request.getEndTime()
            );

            // 11. Create booking
            Booking booking = Booking.builder()
                    .id(UUID.randomUUID())
                    .user(user)
                    .court(court)
                    .bookingDate(request.getBookingDate())
                    .startTime(request.getStartTime())
                    .endTime(request.getEndTime())
                    .status(Booking.STATUS_PENDING)
                    .totalPrice(totalPrice)
                    .isWeekend(isWeekend)
                    .bookingReference(generateBookingReference())
                    .notes(request.getNotes())
                    .build();

            booking = bookingRepository.save(booking);

            log.info("Booking created: BookingReference={}, Court={}, Date={}, Price={}",
                    booking.getBookingReference(), court.getName(),
                    request.getBookingDate(), totalPrice);

            // 12. Initiate payment
            PaymentInitiateResponse paymentResponse = paymentService.initiatePayment(booking.getId());

            // 13. Invalidate availability cache
            availabilityService.invalidateAvailabilityCache(court.getId(), request.getBookingDate());
            availabilityService.invalidateSearchCache();

            // 14. Build and return response
            return buildBookingResponse(booking, paymentResponse);

        } catch (Exception e) {
            // Rollback: release availability lock
            availabilityService.releaseAvailabilityLock(
                    court.getId(), request.getBookingDate(),
                    request.getStartTime(), request.getEndTime());
            throw e;
        }
    }

    /**
     * Get booking by ID
     */
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UUID bookingId, UUID userId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        // Check if user owns the booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only view your own bookings");
        }

        return buildBookingResponse(booking);
    }

    /**
     * Get booking by reference
     */
    @Transactional(readOnly = true)
    public BookingResponse getBookingByReference(String reference, UUID userId) {
        Booking booking = bookingRepository.findByBookingReferenceWithDetails(reference)
                .orElseThrow(() -> new BookingNotFoundException(reference));

        // Check if user owns the booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only view your own bookings");
        }

        return buildBookingResponse(booking);
    }

    /**
     * Get user's bookings with pagination
     */
    @Transactional(readOnly = true)
    public Page<BookingResponse> getUserBookings(UUID userId, String status,
                                               LocalDate dateFrom, LocalDate dateTo,
                                               Pageable pageable) {
        // Validate date range
        if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
            throw new InvalidBookingStatusException("Date from must be before date to");
        }

        Page<Booking> bookings;

        if (status != null && (dateFrom != null || dateTo != null)) {
            // Filter by status and date range
            LocalDate fromDate = dateFrom != null ? dateFrom : LocalDate.now().minusYears(1);
            LocalDate toDate = dateTo != null ? dateTo : LocalDate.now().plusYears(1);
            bookings = bookingRepository.findByStatusAndDateRange(status, fromDate, toDate, pageable);
        } else if (status != null) {
            // Filter by status only
            bookings = bookingRepository.findByStatus(status, pageable);
        } else if (dateFrom != null || dateTo != null) {
            // Filter by date range only
            LocalDate fromDate = dateFrom != null ? dateFrom : LocalDate.now().minusYears(1);
            LocalDate toDate = dateTo != null ? dateTo : LocalDate.now().plusYears(1);
            bookings = bookingRepository.findByDateRange(fromDate, toDate, pageable);
        } else {
            // Get all user bookings
            bookings = bookingRepository.findByUserIdAndDateRange(
                    userId,
                    LocalDate.now().minusMonths(6),
                    LocalDate.now().plusMonths(6),
                    pageable
            );
        }

        return bookings.map(this::buildBookingResponse);
    }

    /**
     * Cancel a booking
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public BookingResponse cancelBooking(UUID bookingId, UUID userId, CancelBookingRequest request) {
        log.info("Cancelling booking: BookingId={}, UserId={}", bookingId, userId);

        // 1. Get booking
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        // 2. Validate ownership
        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only cancel your own bookings");
        }

        // 3. Validate status
        if (!booking.canBeCancelled()) {
            throw new InvalidBookingStatusException(
                    booking.getStatus(),
                    Booking.STATUS_CONFIRMED,
                    "cancel"
            );
        }

        // 4. Check cancellation policy (24 hours before)
        LocalDateTime bookingDateTime = booking.getBookingDateTime();
        if (!DateUtil.isCancellationAllowed(bookingDateTime)) {
            long hoursUntilBooking = DateUtil.getHoursUntilBooking(bookingDateTime);
            throw new CancellationNotAllowedException(hoursUntilBooking);
        }

        // 5. Calculate cancellation fee (50%)
        BigDecimal cancellationFee = PriceCalculator.calculateCancellationFee(booking.getTotalPrice());
        BigDecimal refundAmount = booking.getTotalPrice().subtract(cancellationFee);

        // 6. Process refund
        try {
            paymentService.processRefund(booking.getId(), refundAmount);
        } catch (Exception e) {
            log.error("Failed to process refund for booking: {}", booking.getBookingReference(), e);
            throw new PaymentException("Failed to process refund: " + e.getMessage());
        }

        // 7. Update booking
        booking.cancel(request.getReason(), cancellationFee);

        booking = bookingRepository.save(booking);

        // 8. Release availability lock
        availabilityService.releaseAvailabilityLock(
                booking.getCourt().getId(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime()
        );

        // 9. Invalidate cache
        availabilityService.invalidateAvailabilityCache(
                booking.getCourt().getId(),
                booking.getBookingDate()
        );
        availabilityService.invalidateSearchCache();

        // 10. Send cancellation email
        emailQueueProducer.sendBookingCancellationEmail(booking, refundAmount);

        log.info("Booking cancelled successfully: BookingReference={}, RefundAmount={}",
                booking.getBookingReference(), refundAmount);

        return buildBookingResponse(booking);
    }

    /**
     * Validate booking request
     */
    private void validateBookingRequest(CreateBookingRequest request) {
        if (request.getCourtId() == null) {
            throw new InvalidBookingStatusException("Court ID is required");
        }

        if (request.getBookingDate() == null) {
            throw new InvalidBookingStatusException("Booking date is required");
        }

        if (request.getStartTime() == null) {
            throw new InvalidBookingStatusException("Start time is required");
        }

        if (request.getEndTime() == null) {
            throw new InvalidBookingStatusException("End time is required");
        }

        // Validate booking notes length
        if (request.getNotes() != null && request.getNotes().length() > 500) {
            throw new InvalidBookingStatusException("Notes must not exceed 500 characters");
        }
    }

    /**
     * Build booking response
     */
    private BookingResponse buildBookingResponse(Booking booking) {
        return buildBookingResponse(booking, null);
    }

    /**
     * Build booking response with payment information
     */
    private BookingResponse buildBookingResponse(Booking booking, PaymentInitiateResponse paymentResponse) {
        BookingResponse.BookingResponseBuilder builder = BookingResponse.builder();

        // Basic booking info
        builder.id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .bookingDate(booking.getBookingDate())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .isWeekend(booking.getIsWeekend())
                .notes(booking.getNotes())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt());

        // User info
        if (booking.getUser() != null) {
            builder.userId(booking.getUser().getId())
                    .userEmail(booking.getUser().getEmail())
                    .userName(booking.getUser().getFullName());
        }

        // Court info
        if (booking.getCourt() != null) {
            builder.courtId(booking.getCourt().getId())
                    .courtName(booking.getCourt().getName())
                    .courtType(booking.getCourt().getCourtType())
                    .surfaceType(booking.getCourt().getSurfaceType())
                    .amenities(booking.getCourt().getAmenities());

            // Venue info
            if (booking.getCourt().getVenue() != null) {
                builder.venueId(booking.getCourt().getVenue().getId())
                        .venueName(booking.getCourt().getVenue().getName())
                        .venueAddress(booking.getCourt().getVenue().getAddress())
                        .venuePhoneNumber(booking.getCourt().getVenue().getPhoneNumber());
            }
        }

        // Cancellation info
        if (booking.isCancelled()) {
            builder.cancellationFee(booking.getCancellationFee())
                    .cancelledAt(booking.getCancelledAt())
                    .cancellationReason(booking.getCancellationReason());
        }

        // Payment info
        if (paymentResponse != null) {
            builder.paymentId(paymentResponse.getPaymentId())
                    .paymentReference(paymentResponse.getPaymentReference())
                    .paymentMethod(paymentResponse.getPaymentMethod())
                    .paymentUrl(paymentResponse.getPaymentUrl())
                    .paymentStatus(Payment.STATUS_PROCESSING);
        }

        // Calculated fields
        builder.durationHours(booking.getDurationHours())
                .durationMinutes(booking.getDurationMinutes())
                .canBeCancelled(booking.canBeCancelled())
                .isPastBooking(booking.isPastBooking())
                .hoursUntilBooking(booking.getHoursUntilBooking())
                .refundAmount(booking.getRefundAmount());

        return builder.build();
    }

    /**
     * Generate unique booking reference
     */
    private String generateBookingReference() {
        return "BB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    /**
     * Get booking statistics for a user
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getUserBookingStatistics(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        long totalBookings = bookingRepository.countByUser_UserId(userId);
        long confirmedBookings = bookingRepository.countByUser_UserIdAndStatus(userId, Booking.STATUS_CONFIRMED);
        long completedBookings = bookingRepository.countByUser_UserIdAndStatus(userId, Booking.STATUS_COMPLETED);
        long cancelledBookings = bookingRepository.countByUser_UserIdAndStatus(userId, Booking.STATUS_CANCELLED);

        return Map.of(
                "userId", userId,
                "userEmail", user.getEmail(),
                "totalBookings", totalBookings,
                "confirmedBookings", confirmedBookings,
                "completedBookings", completedBookings,
                "cancelledBookings", cancelledBookings,
                "activeBookings", confirmedBookings,
                "successRate", totalBookings > 0 ?
                        (double) (completedBookings + confirmedBookings) / totalBookings * 100 : 0.0
        );
    }

    /**
     * Check if booking can be modified
     */
    public boolean canModifyBooking(UUID bookingId, UUID userId) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);

        if (booking == null) {
            return false;
        }

        if (!booking.getUser().getId().equals(userId)) {
            return false;
        }

        return booking.canBeCancelled(); // Same criteria as cancellation
    }
}