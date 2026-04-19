package com.badminton.booking.queue.producer;

import com.badminton.booking.config.RabbitMQConfig;
import com.badminton.booking.model.Booking;
import com.badminton.booking.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Producer for payment-related messages
 */
@Component
@RequiredArgsConstructor
public class PaymentQueueProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Send payment processing event
     */
    public void sendPaymentProcessingEvent(Payment payment, Booking booking) {
        try {
            Map<String, Object> message = buildPaymentProcessingMessage(payment, booking);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PAYMENT_EXCHANGE,
                    RabbitMQConfig.PAYMENT_PROCESSING_ROUTING_KEY,
                    message
            );

            log.info("Payment processing event sent: PaymentReference={}, BookingReference={}",
                    payment.getPaymentReference(), booking.getBookingReference());

        } catch (Exception e) {
            log.error("Failed to send payment processing event: PaymentReference={}",
                    payment.getPaymentReference(), e);
        }
    }

    /**
     * Send payment completed event
     */
    public void sendPaymentCompletedEvent(Payment payment, Booking booking) {
        try {
            Map<String, Object> message = buildPaymentCompletedMessage(payment, booking);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PAYMENT_EXCHANGE,
                    RabbitMQConfig.PAYMENT_COMPLETED_ROUTING_KEY,
                    message
            );

            log.info("Payment completed event sent: PaymentReference={}, BookingReference={}",
                    payment.getPaymentReference(), booking.getBookingReference());

        } catch (Exception e) {
            log.error("Failed to send payment completed event: PaymentReference={}",
                    payment.getPaymentReference(), e);
        }
    }

    /**
     * Send payment failed event
     */
    public void sendPaymentFailedEvent(Payment payment, Booking booking, String errorMessage) {
        try {
            Map<String, Object> message = buildPaymentFailedMessage(payment, booking, errorMessage);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PAYMENT_EXCHANGE,
                    RabbitMQConfig.PAYMENT_STATUS_ROUTING_KEY,
                    message
            );

            log.info("Payment failed event sent: PaymentReference={}, BookingReference={}, Error={}",
                    payment.getPaymentReference(), booking.getBookingReference(), errorMessage);

        } catch (Exception e) {
            log.error("Failed to send payment failed event: PaymentReference={}",
                    payment.getPaymentReference(), e);
        }
    }

    /**
     * Build payment processing message
     */
    private Map<String, Object> buildPaymentProcessingMessage(Payment payment, Booking booking) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "PAYMENT_PROCESSING");
        message.put("paymentId", payment.getId());
        message.put("paymentReference", payment.getPaymentReference());
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("amount", payment.getAmount());
        message.put("currency", payment.getCurrency());
        message.put("paymentMethod", payment.getPaymentMethod());
        message.put("paymentUrl", payment.getPaymentUrl());
        message.put("createdAt", payment.getCreatedAt());
        message.put("userId", booking.getUser() != null ? booking.getUser().getId() : null);
        message.put("userEmail", booking.getUser() != null ? booking.getUser().getEmail() : null);
        message.put("userName", booking.getUser() != null ? booking.getUser().getFullName() : null);

        return message;
    }

    /**
     * Build payment completed message
     */
    private Map<String, Object> buildPaymentCompletedMessage(Payment payment, Booking booking) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "PAYMENT_COMPLETED");
        message.put("paymentId", payment.getId());
        message.put("paymentReference", payment.getPaymentReference());
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("amount", payment.getAmount());
        message.put("currency", payment.getCurrency());
        message.put("completedAt", payment.getPaymentCompletedAt());
        message.put("metadata", payment.getMetadata());

        // Booking details
        message.put("courtId", booking.getCourt() != null ? booking.getCourt().getId() : null);
        message.put("courtName", booking.getCourtDisplayName());
        message.put("venueName", booking.getVenueName());
        message.put("bookingDate", booking.getBookingDate());
        message.put("startTime", booking.getStartTime());
        message.put("endTime", booking.getEndTime());
        message.put("totalPrice", booking.getTotalPrice());

        // User details
        message.put("userId", booking.getUser() != null ? booking.getUser().getId() : null);
        message.put("userEmail", booking.getUser() != null ? booking.getUser().getEmail() : null);
        message.put("userName", booking.getUser() != null ? booking.getUser().getFullName() : null);

        return message;
    }

    /**
     * Build payment failed message
     */
    private Map<String, Object> buildPaymentFailedMessage(Payment payment, Booking booking, String errorMessage) {
        Map<String, Object> message = new HashMap<>();

        message.put("messageType", "PAYMENT_FAILED");
        message.put("paymentId", payment.getId());
        message.put("paymentReference", payment.getPaymentReference());
        message.put("bookingId", booking.getId());
        message.put("bookingReference", booking.getBookingReference());
        message.put("amount", payment.getAmount());
        message.put("currency", payment.getCurrency());
        message.put("failureReason", errorMessage);
        message.put("createdAt", payment.getCreatedAt());

        // Booking details
        message.put("courtId", booking.getCourt() != null ? booking.getCourt().getId() : null);
        message.put("courtName", booking.getCourtDisplayName());
        message.put("venueName", booking.getVenueName());
        message.put("bookingDate", booking.getBookingDate());
        message.put("startTime", booking.getStartTime());
        message.put("endTime", booking.getEndTime());

        // User details
        message.put("userId", booking.getUser() != null ? booking.getUser().getId() : null);
        message.put("userEmail", booking.getUser() != null ? booking.getUser().getEmail() : null);
        message.put("userName", booking.getUser() != null ? booking.getUser().getFullName() : null);

        return message;
    }
}