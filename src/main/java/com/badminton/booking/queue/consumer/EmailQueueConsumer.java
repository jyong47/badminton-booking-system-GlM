package com.badminton.booking.queue.consumer;

import com.badminton.booking.model.EmailLog;
import com.badminton.booking.repository.EmailLogRepository;
import com.badminton.booking.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Consumer for email notification messages
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class EmailQueueConsumer {

    private final EmailService emailService;
    private final EmailLogRepository emailLogRepository;

    private static final int MAX_RETRIES = 3;

    /**
     * Consume booking confirmation email messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.email-booking-confirmation:email.booking.confirmation}")
    public void handleBookingConfirmationEmail(@Payload Map<String, Object> message,
                                               @Header(required = false, defaultValue = "0") Integer retryCount) {
        String messageType = (String) message.get("messageType");
        String bookingReference = (String) message.get("bookingReference");
        String recipientEmail = (String) message.get("recipientEmail");

        log.info("Processing booking confirmation email: BookingReference={}, Recipient={}, Retry={}",
                bookingReference, recipientEmail, retryCount);

        try {
            // Prepare email content
            Map<String, Object> templateVariables = prepareEmailVariables(message);
            String subject = "Booking Confirmation - " + bookingReference;

            // Send email
            emailService.sendTemplateEmail(
                    recipientEmail,
                    (String) message.get("recipientName"),
                    "booking-confirmation",
                    templateVariables,
                    subject
            );

            log.info("Booking confirmation email sent successfully: BookingReference={}", bookingReference);

        } catch (Exception e) {
            handleEmailFailure(message, retryCount, "BOOKING_CONFIRMATION", e);
        }
    }

    /**
     * Consume booking cancellation email messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.email-booking-cancelled:email.booking.cancelled}")
    public void handleBookingCancellationEmail(@Payload Map<String, Object> message,
                                              @Header(required = false, defaultValue = "0") Integer retryCount) {
        String messageType = (String) message.get("messageType");
        String bookingReference = (String) message.get("bookingReference");
        String recipientEmail = (String) message.get("recipientEmail");

        log.info("Processing booking cancellation email: BookingReference={}, Recipient={}, Retry={}",
                bookingReference, recipientEmail, retryCount);

        try {
            // Prepare email content
            Map<String, Object> templateVariables = prepareEmailVariables(message);
            String subject = "Booking Cancelled - " + bookingReference;

            // Send email
            emailService.sendTemplateEmail(
                    recipientEmail,
                    (String) message.get("recipientName"),
                    "booking-cancellation",
                    templateVariables,
                    subject
            );

            log.info("Booking cancellation email sent successfully: BookingReference={}", bookingReference);

        } catch (Exception e) {
            handleEmailFailure(message, retryCount, "BOOKING_CANCELLATION", e);
        }
    }

    /**
     * Consume payment failed email messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.email-payment-failed:email.payment.failed}")
    public void handlePaymentFailedEmail(@Payload Map<String, Object> message,
                                         @Header(required = false, defaultValue = "0") Integer retryCount) {
        String messageType = (String) message.get("messageType");
        String bookingReference = (String) message.get("bookingReference");
        String recipientEmail = (String) message.get("recipientEmail");

        log.info("Processing payment failed email: BookingReference={}, Recipient={}, Retry={}",
                bookingReference, recipientEmail, retryCount);

        try {
            // Prepare email content
            Map<String, Object> templateVariables = prepareEmailVariables(message);
            String subject = "Payment Failed - " + bookingReference;

            // Send email
            emailService.sendTemplateEmail(
                    recipientEmail,
                    (String) message.get("recipientName"),
                    "payment-failed",
                    templateVariables,
                    subject
            );

            log.info("Payment failed email sent successfully: BookingReference={}", bookingReference);

        } catch (Exception e) {
            handleEmailFailure(message, retryCount, "PAYMENT_FAILED", e);
        }
    }

    /**
     * Prepare email variables from message
     */
    private Map<String, Object> prepareEmailVariables(Map<String, Object> message) {
        Map<String, Object> variables = new HashMap<>(message);

        // Add common variables
        variables.put("currentYear", java.time.Year.now().getValue());
        variables.put("companyName", "Badminton Booking System");
        variables.put("companyAddress", "Johor Bahru, Malaysia");
        variables.put("supportEmail", "support@badmintonbooking.com");
        variables.put("supportPhone", "+60 12-345-6789");

        // Format dates and times
        if (message.get("bookingDate") != null) {
            variables.put("formattedDate", formatDate(message.get("bookingDate")));
        }

        if (message.get("startTime") != null && message.get("endTime") != null) {
            variables.put("formattedTime", formatTimeRange(
                    message.get("startTime"),
                    message.get("endTime")
            ));
        }

        if (message.get("cancelledAt") != null) {
            variables.put("formattedCancellationDate", formatDateTime(message.get("cancelledAt")));
        }

        if (message.get("completedAt") != null) {
            variables.put("formattedCompletionDate", formatDateTime(message.get("completedAt")));
        }

        return variables;
    }

    /**
     * Handle email failure with retry logic
     */
    private void handleEmailFailure(Map<String, Object> message, int retryCount, String emailType, Exception e) {
        String bookingReference = (String) message.get("bookingReference");

        log.error("Failed to send {} email: BookingReference={}, Retry={}, Error={}",
                emailType, bookingReference, retryCount, e.getMessage(), e);

        if (retryCount < MAX_RETRIES) {
            // Throw exception to trigger retry
            throw new RuntimeException("Email sending failed, will retry", e);
        } else {
            // Max retries reached, log for manual review
            log.error("Max retries reached for {} email: BookingReference={}, Manual review required",
                    emailType, bookingReference);

            // Create email log entry for failed email
            try {
                EmailLog emailLog = EmailLog.builder()
                        .recipientEmail((String) message.get("recipientEmail"))
                        .subject(emailType + " - " + bookingReference)
                        .templateName((String) message.get("templateName"))
                        .status(EmailLog.STATUS_FAILED)
                        .errorMessage(e.getMessage())
                        .retryCount(MAX_RETRIES)
                        .build();

                emailLogRepository.save(emailLog);

                // Log to database for manual review
                log.warn("Failed email logged for manual review: EmailLogId={}", emailLog.getId());

            } catch (Exception logException) {
                log.error("Failed to create email log for failed email", logException);
            }

            // Don't throw exception to avoid infinite loop
            // Message will be moved to DLQ
        }
    }

    /**
     * Format date for email
     */
    private String formatDate(Object dateObj) {
        if (dateObj instanceof java.time.LocalDate) {
            java.time.LocalDate date = (java.time.LocalDate) dateObj;
            return date.format(java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
        }
        return dateObj != null ? dateObj.toString() : "";
    }

    /**
     * Format time range for email
     */
    private String formatTimeRange(Object startTime, Object endTime) {
        String start = startTime != null ? startTime.toString() : "";
        String end = endTime != null ? endTime.toString() : "";
        return start + " - " + end;
    }

    /**
     * Format date time for email
     */
    private String formatDateTime(Object dateTimeObj) {
        if (dateTimeObj instanceof java.time.LocalDateTime) {
            java.time.LocalDateTime dateTime = (java.time.LocalDateTime) dateTimeObj;
            return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm"));
        }
        return dateTimeObj != null ? dateTimeObj.toString() : "";
    }

    /**
     * Handle DLQ messages (dead letter queue)
     */
    @RabbitListener(queues = "${rabbitmq.queues.dlq-email:email.dlq}")
    public void handleDeadLetterQueue(@Payload Map<String, Object> message) {
        String messageType = (String) message.get("messageType");
        String recipientEmail = (String) message.get("recipientEmail");

        log.warn("Received message in DLQ: MessageType={}, Recipient={}", messageType, recipientEmail);

        // Log for manual review
        try {
            EmailLog emailLog = EmailLog.builder()
                    .recipientEmail(recipientEmail)
                    .subject("DLQ - " + messageType)
                    .templateName((String) message.get("templateName"))
                    .status(EmailLog.STATUS_FAILED)
                    .errorMessage("Message sent to DLQ after max retries")
                    .retryCount(MAX_RETRIES)
                    .build();

            emailLogRepository.save(emailLog);

            log.info("DLQ message logged for manual review: EmailLogId={}", emailLog.getId());

        } catch (Exception e) {
            log.error("Failed to process DLQ message", e);
        }
    }
}