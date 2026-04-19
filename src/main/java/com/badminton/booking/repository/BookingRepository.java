package com.badminton.booking.repository;

import com.badminton.booking.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Booking entity
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID>, JpaSpecificationExecutor<Booking> {

    /**
     * Find booking by booking reference
     */
    Optional<Booking> findByBookingReference(String bookingReference);

    /**
     * Find bookings by user
     */
    List<Booking> findByUser_UserId(UUID userId);

    /**
     * Find bookings by user with pagination
     */
    Page<Booking> findByUser_UserId(UUID userId, Pageable pageable);

    /**
     * Find bookings by user and status
     */
    List<Booking> findByUser_UserIdAndStatus(UUID userId, String status);

    /**
     * Find bookings by user and date range with pagination
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.user.id = :userId AND " +
           "b.bookingDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.bookingDate DESC, b.startTime DESC")
    Page<Booking> findByUserIdAndDateRange(
            @Param("userId") UUID userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);

    /**
     * Find bookings by court
     */
    List<Booking> findByCourt_CourtId(UUID courtId);

    /**
     * Find bookings by court and date
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.court.id = :courtId AND " +
           "b.bookingDate = :date " +
           "ORDER BY b.startTime")
    List<Booking> findByCourtIdAndDate(
            @Param("courtId") UUID courtId,
            @Param("date") LocalDate date);

    /**
     * Find bookings by court, date range, and status
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.court.id = :courtId AND " +
           "b.bookingDate BETWEEN :startDate AND :endDate AND " +
           "b.status IN :statuses " +
           "ORDER BY b.bookingDate, b.startTime")
    List<Booking> findByCourtIdAndDateRangeAndStatus(
            @Param("courtId") UUID courtId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<String> statuses);

    /**
     * Find overlapping bookings with PESSIMISTIC WRITE lock
     * This is critical for preventing double-booking
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE " +
           "b.court.id = :courtId AND " +
           "b.bookingDate = :date AND " +
           "b.status IN :statuses AND " +
           "((b.startTime < :endTime) AND (b.endTime > :startTime))")
    List<Booking> findOverlappingBookingsWithLock(
            @Param("courtId") UUID courtId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") List<String> statuses);

    /**
     * Check if time slot is available (no overlapping bookings)
     */
    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE " +
           "b.court.id = :courtId AND " +
           "b.bookingDate = :date AND " +
           "b.status IN :statuses AND " +
           "((b.startTime < :endTime) AND (b.endTime > :startTime))")
    boolean existsOverlappingBooking(
            @Param("courtId") UUID courtId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") List<String> statuses);

    /**
     * Find bookings by status
     */
    List<Booking> findByStatus(String status);

    /**
     * Find bookings by status with pagination
     */
    Page<Booking> findByStatus(String status, Pageable pageable);

    /**
     * Find bookings by status and date range
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.status = :status AND " +
           "b.bookingDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.bookingDate, b.startTime")
    List<Booking> findByStatusAndDateRange(
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find bookings that need to be marked as completed
     * (past booking time and still in confirmed status)
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.status = 'CONFIRMED' AND " +
           "b.bookingDate < :currentDate OR " +
           "(b.bookingDate = :currentDate AND b.endTime < :currentTime)")
    List<Booking> findBookingsToComplete(
            @Param("currentDate") LocalDate currentDate,
            @Param("currentTime") LocalTime currentTime);

    /**
     * Find bookings that need payment reminder
     * (pending payment for more than 15 minutes)
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.status = 'PENDING_PAYMENT' AND " +
           "b.createdAt < :cutoffTime")
    List<Booking> findPendingPaymentBookings(
            @Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find bookings by date
     */
    List<Booking> findByBookingDate(LocalDate date);

    /**
     * Find bookings by date range
     */
    @Query("SELECT b FROM Booking b WHERE " +
           "b.bookingDate BETWEEN :startDate AND :endDate " +
           "ORDER BY b.bookingDate, b.startTime")
    List<Booking> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Count bookings by user and status
     */
    long countByUser_UserIdAndStatus(UUID userId, String status);

    /**
     * Count bookings by court and date
     */
    long countByCourt_CourtIdAndBookingDate(UUID courtId, LocalDate date);

    /**
     * Find bookings with court and user details (JOIN FETCH)
     */
    @Query("SELECT b FROM Booking b " +
           "LEFT JOIN FETCH b.court c " +
           "LEFT JOIN FETCH c.venue " +
           "LEFT JOIN FETCH b.user " +
           "WHERE b.id = :id")
    Optional<Booking> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Find bookings by booking reference with details
     */
    @Query("SELECT b FROM Booking b " +
           "LEFT JOIN FETCH b.court c " +
           "LEFT JOIN FETCH c.venue " +
           "LEFT JOIN FETCH b.user " +
           "WHERE b.bookingReference = :reference")
    Optional<Booking> findByBookingReferenceWithDetails(@Param("reference") String reference);

    /**
     * Get booking statistics for a court
     */
    @Query("SELECT " +
           "COUNT(b) as totalBookings, " +
           "SUM(b.totalPrice) as totalRevenue, " +
           "AVG(b.totalPrice) as averagePrice " +
           "FROM Booking b WHERE " +
           "b.court.id = :courtId AND " +
           "b.bookingDate BETWEEN :startDate AND :endDate AND " +
           "b.status IN :statuses")
    Object[] getCourtStatistics(
            @Param("courtId") UUID courtId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<String> statuses);
}