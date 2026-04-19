package com.badminton.booking.queue.producer;

import com.badminton.booking.config.RabbitMQConfig;
import com.badminton.booking.model.Booking;
import com.badminton.booking.model.Payment;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Producer for email notification messages
 */
@Component
@RequiredArgsConstructor
public class EmailQueueProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailQueueProducer.class);

    private final RabbitTemplate rabbitTemplate;

    /**
     * Send booking confirmation email
     */
    public void sendBookingConfirmationEmail(Booking booking, Payment payment) {
        try {
            Map<String, Object> message = buildBookingConfirmationMessage(booking, payment);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EMAIL_EXCHANGE,
                    RabbitMQConfig.BOOKING_CONFIRMED_ROUTING_KEY,
                    message
            );

            log.info("Booking confirmation email queued: BookingReference={}, Recipient={}",
                    booking.getBookingReference(), getUserEmail(booking));

        } catch (Exception e) {
            log.error("Failed to queue booking confirmation email: BookingReference={}",
                    booking.getBookingReference(), e);
        }
    }

    /**
     * Send booking cancellation email
     */
    public void sendBookingCancellationEmail(Booking booking, java.math.BigDecimal refundAmount) {
        try {
            Map<String, Object> message = buildBookingCancellationMessage(booking, refundAmount);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EMAIL_EXCHANGE,
                    RabbitMQConfig.BOOKING_CANCELLED_ROUTING_KEY,
                    message
            );

            log.info("Booking cancellation email queued: BookingReference={}, Recipient={}",
                    booking.getBookingReference(), getUserEmail(booking));

        } catch (Exception e) {
            log.error("Failed to queue booking cancellation email: BookingReference={}",
                    booking.getBookingReference(), e);
        }
    }

    /**
     * Send payment failed email
     */
    public void sendPaymentFailedEmail(Booking booking, Payment payment, String errorMessage) {
        try {
            Map<String, Object> message = buildPaymentFailedMessage(booking, payment, errorMessage);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EMAIL_EXCHANGE,
                    RabbitMQConfig.PAYMENT_FAILED_ROUTING_KEY,
                    message
            );

            log.info("Payment failed email queued: BookingReference={}, Recipient={}",
                    booking.getBookingReference(), getUserEmail(booking));

        } catch (Exception e) {
            log.error("Failed to queue payment failed email: BookingReference={}",
                    booking.getBookingReference(), e);
        }
    }

    /**
     * Build booking confirmation message
     */
    private Map<String, Object> buildBookingConfirmationMessage(Booking booking, Payment payment) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "BOOKING_CONFIRMATION");
        message.put("templateName", "booking-confirmation");

        // Recipient info
        message.put("recipientEmail", getUserEmail(booking));
        message.put("recipientName", getUserName(booking));

        // Booking details
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("bookingDate", booking.getBookingDate());
        message.put("startTime", booking.getStartTime());
        message.put("endTime", booking.getEndTime());
        message.put("totalPrice", booking.getTotalPrice());
        message.put("isWeekend", booking.getIsWeekend());
        message.put("notes", booking.getNotes());
        message.put("createdAt", booking.getCreatedAt());

        // Court details
        message.put("courtId", booking.getCourt() != null ? booking.getCourt().getId() : null);
        message.put("courtName", booking.getCourtDisplayName());
        message.put("courtType", booking.getCourt() != null ? booking.getCourt().getCourtType() : null);

        // Venue details
        message.put("venueId", booking.getCourt() != null && booking.getCourt().getVenue() != null ?
                booking.getCourt().getVenue().getId() : null);
        message.put("venueName", booking.getVenueName());
        message.put("venueAddress", booking.getVenueAddress());
        message.put("venuePhone", booking.getCourt() != null && booking.getCourt().getVenue() != null ?
                booking.getCourt().getVenue().getPhoneNumber() : null);

        // Payment details
        message.put("paymentId", payment != null ? payment.getId() : null);
        message.put("paymentReference", payment != null ? payment.getPaymentReference() : null);
        message.put("paymentAmount", payment != null ? payment.getAmount() : null);
        message.put("paymentMethod", payment != null ? payment.getPaymentMethod() : null);
        message.put("paymentCompletedAt", payment != null ? payment.getPaymentCompletedAt() : null);

        // User details
        message.put("userId", booking.getUser() != null ? booking.getUser().getId() : null);

        return message;
    }

    /**
     * Build booking cancellation message
     */
    private Map<String, Object> buildBookingCancellationMessage(Booking booking, java.math.BigDecimal refundAmount) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "BOOKING_CANCELLATION");
        message.put("templateName", "booking-cancellation");

        // Recipient info
        message.put("recipientEmail", getUserEmail(booking));
        message.put("recipientName", getUserName(booking));

        // Booking details
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("bookingDate", booking.getBookingDate());
        message.put("startTime", booking.getStartTime());
        message.put("endTime", booking.getEndTime());
        message.put("totalPrice", booking.getTotalPrice());
        message.put("cancellationFee", booking.getCancellationFee());
        message.put("refundAmount", refundAmount);
        message.put("cancellationReason", booking.getCancellationReason());
        message.put("cancelledAt", booking.getCancelledAt());

        // Court details
        message.put("courtId", booking.getCourt() != null ? booking.getCourt().getId() : null);
        message.put("courtName", booking.getCourtDisplayName());

        // Venue details
        message.put("venueName", booking.getVenueName());
        message.put("venueAddress", booking.getVenueAddress());

        // User details
        message.put("userId", booking.getUser() != null ? booking.getUser().getId() : null);

        return message;
    }

    /**
     * Build payment failed message
     */
    private Map<String, Object> buildPaymentFailedMessage(Booking booking, Payment payment, String errorMessage) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "PAYMENT_FAILED");
        message.put("templateName", "payment-failed");

        // Recipient info
        message.put("recipientEmail", getUserEmail(booking));
        message.put("recipientName", getUserName(booking));

        // Booking details
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("bookingDate", booking.getBookingDate());
        message.put("startTime", booking.getStartTime());
        message.put("endTime", booking.getEndTime());
        message.put("totalPrice", booking.getTotalPrice());

        // Court details
        message.put("courtName", booking.getCourtDisplayName());
        message.put("venueName", booking.getVenueName());

        // Payment details
        message.put("paymentId", payment != null ? payment.getId() : null);
        message.put("paymentReference", payment != null ? payment.getPaymentReference() : null);
        message.put("paymentAmount", payment != null ? payment.getAmount() : null);
        message.put("errorMessage", errorMessage);
        message.put("failureReason", payment != null ? payment.getFailureReason() : errorMessage);
        message.put("paymentUrl", payment != null ? payment.getPaymentUrl() : null);

        return message;
    }

    /**
     * Get user email safely
     */
    private String getUserEmail(Booking booking) {
        return booking.getUser() != null ? booking.getUser().getEmail() : "unknown@example.com";
    }

    /**
     * Get user name safely
     */
    private String getUserName(Booking booking) {
        return booking.getUser() != null ? booking.getUser().getFullName() : "Customer";
    }

    /**
     * Send generic email
     */
    public void sendEmail(String templateName, String recipientEmail, String recipientName,
                         Map<String, Object> data) {
        try {
            Map<String, Object> message = new HashMap<>();

            message.put("messageType", "GENERIC_EMAIL");
            message.put("templateName", templateName);
            message.put("recipientEmail", recipientEmail);
            message.put("recipientName", recipientName);
            message.putAll(data);

            // For generic emails, send to booking confirmation queue for now
            // In production, you might want a separate queue
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EMAIL_EXCHANGE,
                    RabbitMQConfig.BOOKING_CONFIRMED_ROUTING_KEY,
                    message
            );

            log.info("Generic email queued: Template={}, Recipient={}", templateName, recipientEmail);

        } catch (Exception e) {
            log.error("Failed to queue generic email: Template={}, Recipient={}",
                    templateName, recipientEmail, e);
        }
    }
}