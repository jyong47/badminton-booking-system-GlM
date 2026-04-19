package com.badminton.booking.repository;

import com.badminton.booking.model.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID>, JpaSpecificationExecutor<Payment> {

    /**
     * Find payment by payment reference
     */
    Optional<Payment> findByPaymentReference(String paymentReference);

    /**
     * Find payment by payment reference with lock for callback processing
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.paymentReference = :reference")
    Optional<Payment> findByPaymentReferenceWithLock(@Param("reference") String reference);

    /**
     * Find payments by booking
     */
    List<Payment> findByBooking_BookingId(UUID bookingId);

    /**
     * Find payment by booking
     */
    Optional<Payment> findByBooking_BookingId(UUID bookingId);

    /**
     * Find payments by booking with lock
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.booking.id = :bookingId")
    Optional<Payment> findByBookingIdWithLock(@Param("bookingId") UUID bookingId);

    /**
     * Find payments by status
     */
    List<Payment> findByStatus(String status);

    /**
     * Find payments by status with pagination
     */
    Page<Payment> findByStatus(String status, Pageable pageable);

    /**
     * Find payments by status and creation date range
     */
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status = :status AND " +
           "p.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY p.createdAt DESC")
    List<Payment> findByStatusAndDateRange(
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find expired pending payments (older than 30 minutes)
     */
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status = 'PENDING' AND " +
           "p.createdAt < :cutoffTime")
    List<Payment> findExpiredPendingPayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find payments that are processing but not completed (stuck payments)
     */
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status = 'PROCESSING' AND " +
           "p.createdAt < :cutoffTime")
    List<Payment> findStuckProcessingPayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find successful payments (completed or refunded)
     */
    @Query("SELECT p FROM Payment p WHERE " +
           "p.booking.id = :bookingId AND " +
           "p.status IN ('COMPLETED', 'REFUNDED') " +
           "ORDER BY p.createdAt DESC")
    List<Payment> findSuccessfulPaymentsByBooking(@Param("bookingId") UUID bookingId);

    /**
     * Find refunded payments
     */
    List<Payment> findByStatusAndRefundAmountIsNotNull(String status);

    /**
     * Find payments by payment method
     */
    List<Payment> findByPaymentMethod(String paymentMethod);

    /**
     * Count payments by status
     */
    long countByStatus(String status);

    /**
     * Count payments by booking
     */
    long countByBooking_BookingId(UUID bookingId);

    /**
     * Get payment statistics for date range
     */
    @Query("SELECT " +
           "COUNT(p) as totalPayments, " +
           "SUM(p.amount) as totalAmount, " +
           "COUNT(CASE WHEN p.status = 'COMPLETED' THEN 1 END) as successfulPayments, " +
           "COUNT(CASE WHEN p.status = 'FAILED' THEN 1 END) as failedPayments " +
           "FROM Payment p WHERE " +
           "p.createdAt BETWEEN :startDate AND :endDate")
    Object[] getPaymentStatistics(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find payments with booking details (JOIN FETCH)
     */
    @Query("SELECT p FROM Payment p " +
           "LEFT JOIN FETCH p.booking b " +
           "LEFT JOIN FETCH b.user " +
           "WHERE p.id = :id")
    Optional<Payment> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Check if payment exists by reference
     */
    boolean existsByPaymentReference(String paymentReference);

    /**
     * Find payments that need status check (external payment provider)
     */
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status IN ('PENDING', 'PROCESSING') AND " +
           "p.createdAt BETWEEN :startTime AND :endTime")
    List<Payment> findPaymentsForStatusCheck(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * Find payments by user (via booking)
     */
    @Query("SELECT p FROM Payment p " +
           "JOIN p.booking b " +
           "WHERE b.user.id = :userId " +
           "ORDER BY p.createdAt DESC")
    List<Payment> findByUserId(@Param("userId") UUID userId);

    /**
     * Find payments by user with pagination
     */
    @Query("SELECT p FROM Payment p " +
           "JOIN p.booking b " +
           "WHERE b.user.id = :userId " +
           "ORDER BY p.createdAt DESC")
    Page<Payment> findByUserId(@Param("userId") UUID userId, Pageable pageable);
}