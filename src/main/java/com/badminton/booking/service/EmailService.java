package com.badminton.booking.service;

import com.badminton.booking.model.Booking;
import com.badminton.booking.model.EmailLog;
import com.badminton.booking.repository.EmailLogRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Service for sending email notifications
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;

    private static final String FROM_EMAIL = "bookings@badmintonbooking.com";
    private static final String FROM_NAME = "Badminton Booking System";

    /**
     * Send booking confirmation email
     */
    @Transactional
    public void sendBookingConfirmationEmail(UUID bookingId) {
        // This method would fetch booking details and send email
        // For now, it's a placeholder for the implementation
        log.info("Sending booking confirmation email for booking: {}", bookingId);
    }

    /**
     * Send booking cancellation email
     */
    @Transactional
    public void sendBookingCancellationEmail(UUID bookingId) {
        // This method would fetch booking details and send email
        // For now, it's a placeholder for the implementation
        log.info("Sending booking cancellation email for booking: {}", bookingId);
    }

    /**
     * Send payment failed email
     */
    @Transactional
    public void sendPaymentFailedEmail(UUID bookingId) {
        // This method would fetch booking details and send email
        // For now, it's a placeholder for the implementation
        log.info("Sending payment failed email for booking: {}", bookingId);
    }

    /**
     * Send email using template
     */
    @Transactional
    public EmailLog sendTemplateEmail(String toEmail, String toName, String templateName,
                                     Map<String, Object> templateVariables, String subject) {
        try {
            // Create email log entry
            EmailLog emailLog = EmailLog.builder()
                    .recipientEmail(toEmail)
                    .subject(subject)
                    .templateName(templateName)
                    .status(EmailLog.STATUS_PENDING)
                    .build();

            emailLog = emailLogRepository.save(emailLog);

            // Prepare Thymeleaf context
            Context context = new Context();
            context.setVariables(templateVariables);

            // Process template
            String htmlContent = templateEngine.process(templateName, context);

            // Create and send email
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(FROM_EMAIL, FROM_NAME);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // HTML content

            mailSender.send(mimeMessage);

            // Update email log
            emailLog.markAsSent();
            emailLogRepository.save(emailLog);

            log.info("Email sent successfully: Template={}, To={}, EmailLogId={}",
                    templateName, toEmail, emailLog.getId());

            return emailLog;

        } catch (Exception e) {
            log.error("Failed to send email: Template={}, To={}", templateName, toEmail, e);

            // Try to find and update the email log
            try {
                EmailLog emailLog = emailLogRepository.findLatestByBookingIdAndTemplateName(
                        (UUID) templateVariables.getOrDefault("bookingId", null), templateName)
                        .orElse(null);

                if (emailLog != null) {
                    emailLog.markAsFailed(e.getMessage());
                    emailLog.incrementRetryCount();
                    emailLogRepository.save(emailLog);
                }
            } catch (Exception logException) {
                log.error("Failed to update email log", logException);
            }

            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Send simple text email
     */
    @Transactional
    public void sendSimpleEmail(String toEmail, String toName, String subject, String content) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(FROM_EMAIL, FROM_NAME);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(content, false); // Plain text

            mailSender.send(mimeMessage);

            log.info("Simple email sent successfully: To={}", toEmail);

        } catch (Exception e) {
            log.error("Failed to send simple email: To={}", toEmail, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Retry failed emails
     */
    @Transactional
    public void retryFailedEmails() {
        LocalDateTime sinceTime = LocalDateTime.now().minusHours(24);
        List<EmailLog> failedEmails = emailLogRepository.findRetryableFailedEmails(sinceTime);

        log.info("Found {} failed emails to retry", failedEmails.size());

        for (EmailLog emailLog : failedEmails) {
            try {
                // In a real implementation, you would re-send the email here
                // For now, just log the retry attempt
                log.info("Retrying email: EmailLogId={}, Recipient={}", emailLog.getId(), emailLog.getRecipientEmail());

                emailLog.incrementRetryCount();
                emailLogRepository.save(emailLog);

            } catch (Exception e) {
                log.error("Failed to retry email: EmailLogId={}", emailLog.getId(), e);
            }
        }
    }

    /**
     * Get email statistics
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getEmailStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        Object[] stats = emailLogRepository.getEmailStatistics(startDate, endDate);

        return Map.of(
                "totalEmails", stats[0],
                "sentEmails", stats[1],
                "failedEmails", stats[2],
                "averageRetryCount", stats[3]
        );
    }

    /**
     * Clean up old sent emails
     */
    @Transactional
    public int cleanupOldEmails(LocalDateTime cutoffDate) {
        int deleted = emailLogRepository.deleteOldSentEmails(cutoffDate);
        log.info("Cleaned up {} old sent emails", deleted);
        return deleted;
    }
}