package com.badminton.booking.queue.consumer;

import com.badminton.booking.model.Booking;
import com.badminton.booking.queue.producer.EmailQueueProducer;
import com.badminton.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Consumer for payment-related messages
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentQueueConsumer {

    private final BookingRepository bookingRepository;
    private final EmailQueueProducer emailQueueProducer;

    /**
     * Consume payment processing messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.payment-processing:payment.processing}")
    @Transactional
    public void handlePaymentProcessing(@Payload Map<String, Object> message,
                                       @Header(required = false, defaultValue = "0") Integer retryCount) {
        String paymentReference = (String) message.get("paymentReference");
        String bookingReference = (String) message.get("bookingReference");

        log.info("Processing payment processing event: PaymentReference={}, BookingReference={}, Retry={}",
                paymentReference, bookingReference, retryCount);

        try {
            // In a real implementation, you might:
            // 1. Update payment status in database
            // 2. Send notifications to user
            // 3. Update booking status if needed
            // 4. Trigger other business processes

            log.info("Payment processing event handled successfully: PaymentReference={}", paymentReference);

        } catch (Exception e) {
            log.error("Failed to process payment processing event: PaymentReference={}", paymentReference, e);

            if (retryCount < 3) {
                throw new RuntimeException("Failed to process payment processing, will retry", e);
            } else {
                log.error("Max retries reached for payment processing: PaymentReference={}", paymentReference);
                // Don't throw to avoid infinite loop
            }
        }
    }

    /**
     * Consume payment completed messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.payment-completed:payment.completed}")
    @Transactional
    public void handlePaymentCompleted(@Payload Map<String, Object> message,
                                       @Header(required = false, defaultValue = "0") Integer retryCount) {
        String paymentReference = (String) message.get("paymentReference");
        String bookingReference = (String) message.get("bookingReference");

        log.info("Processing payment completed event: PaymentReference={}, BookingReference={}, Retry={}",
                paymentReference, bookingReference, retryCount);

        try {
            // Get booking details
            UUID bookingId = (UUID) message.get("bookingId");
            Booking booking = bookingRepository.findById(bookingId).orElse(null);

            if (booking != null) {
                // Update booking status to confirmed if not already confirmed
                if (!Booking.STATUS_CONFIRMED.equals(booking.getStatus())) {
                    booking.setStatus(Booking.STATUS_CONFIRMED);
                    bookingRepository.save(booking);
                    log.info("Booking status updated to confirmed: BookingReference={}", bookingReference);
                }

                // Send confirmation email (if not already sent by payment service)
                // This is a safety net in case the payment service didn't send it
                // emailQueueProducer.sendBookingConfirmationEmail(booking, payment);
            }

            log.info("Payment completed event handled successfully: PaymentReference={}", paymentReference);

        } catch (Exception e) {
            log.error("Failed to process payment completed event: PaymentReference={}", paymentReference, e);

            if (retryCount < 3) {
                throw new RuntimeException("Failed to process payment completed, will retry", e);
            } else {
                log.error("Max retries reached for payment completed: PaymentReference={}", paymentReference);
                // Don't throw to avoid infinite loop
            }
        }
    }

    /**
     * Consume payment failed messages
     */
    @RabbitListener(queues = "${rabbitmq.queues.payment-failed:payment.failed}")
    @Transactional
    public void handlePaymentFailed(@Payload Map<String, Object> message,
                                   @Header(required = false, defaultValue = "0") Integer retryCount) {
        String paymentReference = (String) message.get("paymentReference");
        String bookingReference = (String) message.get("bookingReference");
        String failureReason = (String) message.get("failureReason");

        log.info("Processing payment failed event: PaymentReference={}, BookingReference={}, Reason={}, Retry={}",
                paymentReference, bookingReference, failureReason, retryCount);

        try {
            // Get booking details
            UUID bookingId = (UUID) message.get("bookingId");
            Booking booking = bookingRepository.findById(bookingId).orElse(null);

            if (booking != null) {
                // Update booking status back to pending if it was pending payment
                if (Booking.STATUS_PENDING_PAYMENT.equals(booking.getStatus())) {
                    booking.setStatus(Booking.STATUS_PENDING);
                    bookingRepository.save(booking);
                    log.info("Booking status reverted to pending: BookingReference={}", bookingReference);
                }

                // Send payment failed email
                // This is a safety net in case the payment service didn't send it
                // emailQueueProducer.sendPaymentFailedEmail(booking, payment, failureReason);
            }

            log.info("Payment failed event handled successfully: PaymentReference={}", paymentReference);

        } catch (Exception e) {
            log.error("Failed to process payment failed event: PaymentReference={}", paymentReference, e);

            if (retryCount < 3) {
                throw new RuntimeException("Failed to process payment failed, will retry", e);
            } else {
                log.error("Max retries reached for payment failed: PaymentReference={}", paymentReference);
                // Don't throw to avoid infinite loop
            }
        }
    }

    /**
     * Handle DLQ messages for payment (dead letter queue)
     */
    @RabbitListener(queues = "${rabbitmq.queues.dlq-payment:payment.dlq}")
    @Transactional
    public void handlePaymentDeadLetterQueue(@Payload Map<String, Object> message) {
        String messageType = (String) message.get("messageType");
        String paymentReference = (String) message.get("paymentReference");

        log.warn("Received payment message in DLQ: MessageType={}, PaymentReference={}", messageType, paymentReference);

        // Log for manual review and potential intervention
        try {
            // In a real implementation, you might:
            // 1. Create alert/notification for operations team
            // 2. Store failed message in database for review
            // 3. Trigger manual reconciliation process

            log.warn("Payment DLQ message logged for manual review: PaymentReference={}", paymentReference);

        } catch (Exception e) {
            log.error("Failed to process payment DLQ message", e);
        }
    }

    /**
     * Process payment timeout (scheduled job)
     */
    @Transactional
    public void processPaymentTimeouts() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(30); // 30 minutes timeout

        try {
            // Find pending payment bookings that have timed out
            List<Booking> timedOutBookings = bookingRepository.findPendingPaymentBookings(cutoffTime);

            log.info("Found {} timed out payment bookings", timedOutBookings.size());

            for (Booking booking : timedOutBookings) {
                try {
                    // Revert booking status to pending
                    booking.setStatus(Booking.STATUS_PENDING);
                    bookingRepository.save(booking);

                    log.info("Timed out booking reverted to pending: BookingReference={}", booking.getBookingReference());

                    // Send notification to user about payment timeout
                    // emailQueueProducer.sendPaymentTimeoutEmail(booking);

                } catch (Exception e) {
                    log.error("Failed to process timed out booking: BookingReference={}",
                            booking.getBookingReference(), e);
                }
            }

        } catch (Exception e) {
            log.error("Failed to process payment timeouts", e);
        }
    }

    /**
     * Reconcile payment status with external payment provider (scheduled job)
     */
    @Transactional
    public void reconcilePaymentStatus() {
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now();

        try {
            // In a real implementation, you would:
            // 1. Get pending/processing payments from database
            // 2. Query external payment provider for status
            // 3. Update database with actual status
            // 4. Trigger appropriate actions based on status

            log.info("Payment reconciliation completed: TimeRange={} to {}", startTime, endTime);

        } catch (Exception e) {
            log.error("Failed to reconcile payment status", e);
        }
    }
}