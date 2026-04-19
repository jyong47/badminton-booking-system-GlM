package com.badminton.booking.repository;

import com.badminton.booking.model.EmailLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for EmailLog entity
 */
@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, UUID>, JpaSpecificationExecutor<EmailLog> {

    /**
     * Find email logs by recipient email
     */
    List<EmailLog> findByRecipientEmail(String recipientEmail);

    /**
     * Find email logs by recipient email with pagination
     */
    Page<EmailLog> findByRecipientEmail(String recipientEmail, Pageable pageable);

    /**
     * Find email logs by booking
     */
    List<EmailLog> findByBooking_BookingId(UUID bookingId);

    /**
     * Find email logs by status
     */
    List<EmailLog> findByStatus(String status);

    /**
     * Find email logs by status with pagination
     */
    Page<EmailLog> findByStatus(String status, Pageable pageable);

    /**
     * Find email logs by template name
     */
    List<EmailLog> findByTemplateName(String templateName);

    /**
     * Find failed email logs that can be retried
     * (failed status and retry count < 3)
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.status = 'FAILED' AND " +
           "e.retryCount < 3 AND " +
           "e.createdAt >= :sinceTime " +
           "ORDER BY e.createdAt ASC")
    List<EmailLog> findRetryableFailedEmails(@Param("sinceTime") LocalDateTime sinceTime);

    /**
     * Find email logs by booking and template name
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.booking.id = :bookingId AND " +
           "e.templateName = :templateName " +
           "ORDER BY e.createdAt DESC")
    List<EmailLog> findByBookingIdAndTemplateName(
            @Param("bookingId") UUID bookingId,
            @Param("templateName") String templateName);

    /**
     * Find latest email log by booking and template name
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.booking.id = :bookingId AND " +
           "e.templateName = :templateName " +
           "ORDER BY e.createdAt DESC " +
           "LIMIT 1")
    Optional<EmailLog> findLatestByBookingIdAndTemplateName(
            @Param("bookingId") UUID bookingId,
            @Param("templateName") String templateName);

    /**
     * Find email logs by date range
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY e.createdAt DESC")
    List<EmailLog> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Count email logs by status
     */
    long countByStatus(String status);

    /**
     * Count email logs by booking
     */
    long countByBooking_BookingId(UUID bookingId);

    /**
     * Count email logs by recipient and status
     */
    long countByRecipientEmailAndStatus(String recipientEmail, String status);

    /**
     * Get email statistics for date range
     */
    @Query("SELECT " +
           "COUNT(e) as totalEmails, " +
           "COUNT(CASE WHEN e.status = 'SENT' THEN 1 END) as sentEmails, " +
           "COUNT(CASE WHEN e.status = 'FAILED' THEN 1 END) as failedEmails, " +
           "AVG(e.retryCount) as averageRetryCount " +
           "FROM EmailLog e WHERE " +
           "e.createdAt BETWEEN :startDate AND :endDate")
    Object[] getEmailStatistics(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find email logs by recipient email and status with pagination
     */
    Page<EmailLog> findByRecipientEmailAndStatus(
            String recipientEmail,
            String status,
            Pageable pageable);

    /**
     * Find email logs that are stuck in pending status
     * (pending for more than 5 minutes)
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.status = 'PENDING' AND " +
           "e.createdAt < :cutoffTime")
    List<EmailLog> findStuckPendingEmails(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find email logs with booking details (JOIN FETCH)
     */
    @Query("SELECT e FROM EmailLog e " +
           "LEFT JOIN FETCH e.booking b " +
           "LEFT JOIN FETCH b.user " +
           "WHERE e.id = :id")
    Optional<EmailLog> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Find email logs by multiple statuses
     */
    List<EmailLog> findByStatusIn(List<String> statuses);

    /**
     * Find email logs by template name and status
     */
    List<EmailLog> findByTemplateNameAndStatus(String templateName, String status);

    /**
     * Delete old email logs (cleanup job)
     */
    @Query("DELETE FROM EmailLog e WHERE " +
           "e.createdAt < :cutoffDate AND " +
           "e.status = 'SENT'")
    int deleteOldSentEmails(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find email logs that need to be sent (pending status)
     */
    @Query("SELECT e FROM EmailLog e WHERE " +
           "e.status = 'PENDING' AND " +
           "e.retryCount = 0 " +
           "ORDER BY e.createdAt ASC")
    List<EmailLog> findPendingEmailsToSend();
}