package com.badminton.booking.service;

import com.badminton.booking.config.TNGPaymentConfig;
import com.badminton.booking.dto.response.PaymentInitiateResponse;
import com.badminton.booking.dto.response.PaymentResponse;
import com.badminton.booking.exception.*;
import com.badminton.booking.model.Booking;
import com.badminton.booking.model.Payment;
import com.badminton.booking.queue.producer.EmailQueueProducer;
import com.badminton.booking.queue.producer.PaymentQueueProducer;
import com.badminton.booking.repository.BookingRepository;
import com.badminton.booking.repository.PaymentRepository;
import com.badminton.booking.util.PriceCalculator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for handling payment operations
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final TNGPaymentClient tngPaymentClient;
    private final TNGPaymentConfig.TNGPaymentProperties tngProperties;
    private final PaymentQueueProducer paymentQueueProducer;
    private final EmailQueueProducer emailQueueProducer;

    /**
     * Initiate payment for a booking
     */
    @Transactional
    public PaymentInitiateResponse initiatePayment(UUID bookingId) {
        // 1. Validate and get booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        // 2. Check if payment can be initiated
        if (!canInitiatePayment(booking)) {
            throw new InvalidBookingStatusException(
                    booking.getStatus(),
                    Booking.STATUS_PENDING,
                    "initiate payment"
            );
        }

        // 3. Check if payment already exists
        paymentRepository.findByBookingId(bookingId)
                .ifPresent(payment -> {
                    if (!payment.isTerminal()) {
                        throw new PaymentException("Payment already in progress for this booking");
                    }
                });

        // 4. Create payment record
        Payment payment = Payment.builder()
                .id(UUID.randomUUID())
                .booking(booking)
                .paymentReference(generatePaymentReference())
                .amount(booking.getTotalPrice())
                .currency(TNGPaymentConfig.Currency.MYR)
                .status(Payment.STATUS_PENDING)
                .paymentMethod(TNGPaymentConfig.PaymentMethods.TNG_EWALLET)
                .build();

        // 5. Call TNG API
        try {
            TNGPaymentClient.TNGPaymentRequest tngRequest = buildTNGPaymentRequest(booking, payment);
            TNGPaymentClient.TNGPaymentResponse tngResponse = tngPaymentClient.createPayment(tngRequest);

            payment.setPaymentUrl(tngResponse.getPaymentUrl());
            payment.setStatus(Payment.STATUS_PROCESSING);
            payment.setMetadata(buildPaymentMetadata(tngResponse));

            // 6. Update booking status
            booking.setStatus(Booking.STATUS_PENDING_PAYMENT);

            // 7. Save payment
            payment = paymentRepository.save(payment);
            bookingRepository.save(booking);

            // 8. Publish payment processing event
            paymentQueueProducer.sendPaymentProcessingEvent(payment, booking);

            log.info("Payment initiated successfully: PaymentReference={}, BookingReference={}",
                    payment.getPaymentReference(), booking.getBookingReference());

            return PaymentInitiateResponse.builder()
                    .paymentId(payment.getId())
                    .bookingId(booking.getId())
                    .bookingReference(booking.getBookingReference())
                    .paymentReference(payment.getPaymentReference())
                    .amount(payment.getAmount())
                    .currency(payment.getCurrency())
                    .paymentMethod(payment.getPaymentMethod())
                    .paymentUrl(payment.getPaymentUrl())
                    .expiresAt(LocalDateTime.now().plus(tngProperties.getPaymentTimeout()))
                    .expiresInSeconds((int) tngProperties.getPaymentTimeout().toSeconds())
                    .build();

        } catch (PaymentException e) {
            // Handle TNG API failure
            payment.setStatus(Payment.STATUS_FAILED);
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);

            // Publish payment failed event
            paymentQueueProducer.sendPaymentFailedEvent(payment, booking, e.getMessage());

            throw e;
        }
    }

    /**
     * Handle payment callback from TNG
     * This method should be idempotent
     */
    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public void handlePaymentCallback(TNGPaymentCallbackRequest callback) {
        log.info("Processing payment callback: PaymentReference={}, Status={}",
                callback.getPaymentReference(), callback.getStatus());

        // 1. Find payment by reference with lock
        Payment payment = paymentRepository.findByPaymentReferenceWithLock(callback.getPaymentReference())
                .orElseThrow(() -> new PaymentNotFoundException(callback.getPaymentReference()));

        // 2. Check if already processed (idempotency)
        if (payment.isTerminal()) {
            log.info("Payment already processed: PaymentReference={}, Status={}",
                    payment.getPaymentReference(), payment.getStatus());
            return;
        }

        // 3. Record callback received
        payment.recordCallback();

        // 4. Process based on callback status
        if (callback.isSuccess()) {
            processSuccessfulPayment(payment, callback);
        } else {
            processFailedPayment(payment, callback);
        }

        // 5. Save payment
        paymentRepository.save(payment);

        log.info("Payment callback processed: PaymentReference={}, NewStatus={}",
                payment.getPaymentReference(), payment.getStatus());
    }

    /**
     * Process refund for a payment
     */
    @Transactional
    public PaymentRefundResponse processRefund(UUID bookingId, BigDecimal refundAmount) {
        // 1. Get booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException(bookingId));

        // 2. Get successful payment
        Payment payment = paymentRepository.findSuccessfulPaymentsByBooking(bookingId).stream()
                .findFirst()
                .orElseThrow(() -> new PaymentException("No successful payment found for booking"));

        // 3. Validate refund amount
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0 ||
            refundAmount.compareTo(payment.getAmount()) > 0) {
            throw new PaymentException("Invalid refund amount");
        }

        // 4. Call TNG refund API
        try {
            String reason = String.format("Booking cancellation - %s", booking.getBookingReference());
            TNGPaymentClient.TNGRefundResponse tngResponse = tngPaymentClient.processRefund(
                    payment.getId().toString(),
                    refundAmount,
                    reason
            );

            // 5. Update payment
            payment.setRefundAmount(refundAmount);
            payment.setRefundReference(tngResponse.getRefundReference());
            payment.setRefundedAt(LocalDateTime.now());
            payment.setStatus(Payment.STATUS_REFUNDED);

            paymentRepository.save(payment);

            log.info("Refund processed: PaymentReference={}, RefundReference={}, RefundAmount={}",
                    payment.getPaymentReference(), tngResponse.getRefundReference(), refundAmount);

            return PaymentRefundResponse.builder()
                    .paymentId(payment.getId())
                    .bookingId(booking.getId())
                    .refundAmount(refundAmount)
                    .refundReference(tngResponse.getRefundReference())
                    .refundedAt(payment.getRefundedAt())
                    .build();

        } catch (PaymentException e) {
            log.error("Failed to process refund: PaymentId={}, Amount={}", payment.getId(), refundAmount, e);
            throw new PaymentException("Failed to process refund: " + e.getMessage(), e);
        }
    }

    /**
     * Get payment details
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentDetails(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        Booking booking = payment.getBooking();

        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(booking.getId())
                .bookingReference(booking.getBookingReference())
                .paymentReference(payment.getPaymentReference())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .paymentUrl(payment.getPaymentUrl())
                .createdAt(payment.getCreatedAt())
                .paymentCompletedAt(payment.getPaymentCompletedAt())
                .paymentCallbackReceivedAt(payment.getPaymentCallbackReceivedAt())
                .refundAmount(payment.getRefundAmount())
                .refundReference(payment.getRefundReference())
                .refundedAt(payment.getRefundedAt())
                .failureReason(payment.getFailureReason())
                .metadata(payment.getMetadata())
                .isCompleted(payment.isCompleted())
                .isFailed(payment.isFailed())
                .isRefunded(payment.isRefunded())
                .isPending(payment.isPending())
                .isProcessing(payment.isProcessing())
                .paymentDurationMinutes(payment.getPaymentDurationMinutes())
                .isExpired(payment.isExpired())
                .build();
    }

    /**
     * Get payment by booking
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBooking(UUID bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new PaymentNotFoundException("No payment found for booking"));

        return getPaymentDetails(payment.getId());
    }

    /**
     * Check if payment can be initiated for a booking
     */
    private boolean canInitiatePayment(Booking booking) {
        return Booking.STATUS_PENDING.equals(booking.getStatus());
    }

    /**
     * Build TNG payment request
     */
    private TNGPaymentClient.TNGPaymentRequest buildTNGPaymentRequest(Booking booking, Payment payment) {
        TNGPaymentClient.TNGPaymentRequest request = new TNGPaymentClient.TNGPaymentRequest();

        request.setMerchantId(tngProperties.getMerchantId());
        request.setOrderId(booking.getBookingReference());
        request.setAmount(payment.getAmount());
        request.setCurrency(payment.getCurrency());
        request.setDescription("Badminton Court Booking - " + booking.getCourtDisplayName());
        request.setReturnUrl(tngProperties.getWebhookUrl() + "/return");
        request.setCallbackUrl(tngProperties.getWebhookUrl());
        request.setCancelUrl(tngProperties.getWebhookUrl() + "/cancel");

        // Add metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("bookingId", booking.getId().toString());
        metadata.put("bookingReference", booking.getBookingReference());
        metadata.put("courtId", booking.getCourt().getId().toString());
        metadata.put("courtName", booking.getCourtDisplayName());
        metadata.put("bookingDate", booking.getBookingDate().toString());
        metadata.put("bookingTime", booking.getStartTime() + " - " + booking.getEndTime());
        request.setMetadata(metadata);

        return request;
    }

    /**
     * Build payment metadata from TNG response
     */
    private Map<String, Object> buildPaymentMetadata(TNGPaymentClient.TNGPaymentResponse tngResponse) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("tngTransactionId", tngResponse.getTransactionId());
        metadata.put("tngPaymentUrl", tngResponse.getPaymentUrl());
        metadata.put("tngQrCode", tngResponse.getQrCode());
        metadata.put("tngStatus", tngResponse.getStatus());
        if (tngResponse.getExpiresAt() != null) {
            metadata.put("tngExpiresAt", tngResponse.getExpiresAt().toString());
        }
        return metadata;
    }

    /**
     * Process successful payment
     */
    private void processSuccessfulPayment(Payment payment, TNGPaymentCallbackRequest callback) {
        payment.complete();

        // Update booking status
        Booking booking = payment.getBooking();
        booking.confirm();
        bookingRepository.save(booking);

        // Publish payment completed event
        paymentQueueProducer.sendPaymentCompletedEvent(payment, booking);

        // Send confirmation email
        emailQueueProducer.sendBookingConfirmationEmail(booking, payment);

        log.info("Payment completed successfully: PaymentReference={}, BookingReference={}",
                payment.getPaymentReference(), booking.getBookingReference());
    }

    /**
     * Process failed payment
     */
    private void processFailedPayment(Payment payment, TNGPaymentCallbackRequest callback) {
        payment.fail(callback.getErrorMessage());

        // Update booking status back to pending
        Booking booking = payment.getBooking();
        booking.setStatus(Booking.STATUS_PENDING);
        bookingRepository.save(booking);

        // Publish payment failed event
        paymentQueueProducer.sendPaymentFailedEvent(payment, booking, callback.getErrorMessage());

        // Send payment failed email
        emailQueueProducer.sendPaymentFailedEmail(booking, payment, callback.getErrorMessage());

        log.warn("Payment failed: PaymentReference={}, BookingReference={}, Reason={}",
                payment.getPaymentReference(), booking.getBookingReference(), callback.getErrorMessage());
    }

    /**
     * Generate unique payment reference
     */
    private String generatePaymentReference() {
        return "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}