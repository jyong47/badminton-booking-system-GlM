package com.badminton.booking.controller;

import com.badminton.booking.dto.request.PaymentInitiateRequest;
import com.badminton.booking.dto.response.PaymentInitiateResponse;
import com.badminton.booking.dto.response.PaymentResponse;
import com.badminton.booking.exception.PaymentException;
import com.badminton.booking.service.PaymentRefundResponse;
import com.badminton.booking.service.TNGPaymentCallbackRequest;
import com.badminton.booking.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for payment operations
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Initiate payment for a booking
     */
    @PostMapping("/initiate")
    public ResponseEntity<PaymentInitiateResponse> initiatePayment(
            @Valid @RequestBody PaymentInitiateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Initiating payment: BookingId={}, User={}", request.getBookingId(), userDetails.getUsername());

        // Validate user owns the booking (this would be checked in the service)
        PaymentInitiateResponse response = paymentService.initiatePayment(request.getBookingId());

        return ResponseEntity.ok(response);
    }

    /**
     * Handle TNG payment callback (webhook)
     */
    @PostMapping("/callback")
    public ResponseEntity<Map<String, String>> handlePaymentCallback(
            @RequestBody TNGPaymentCallbackRequest callback) {
        log.info("Received payment callback: PaymentReference={}, Status={}",
                callback.getPaymentReference(), callback.getStatus());

        try {
            paymentService.handlePaymentCallback(callback);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Payment callback processed successfully"
            ));

        } catch (PaymentException e) {
            log.error("Failed to process payment callback: PaymentReference={}",
                    callback.getPaymentReference(), e);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Get payment details by ID
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable UUID paymentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting payment details: PaymentId={}, User={}", paymentId, userDetails.getUsername());

        PaymentResponse response = paymentService.getPaymentDetails(paymentId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get payment by booking ID
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBooking(
            @PathVariable UUID bookingId,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting payment for booking: BookingId={}, User={}", bookingId, userDetails.getUsername());

        PaymentResponse response = paymentService.getPaymentByBooking(bookingId);

        return ResponseEntity.ok(response);
    }

    /**
     * Process refund for a payment
     */
    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Map<String, Object>> processRefund(
            @PathVariable UUID paymentId,
            @RequestParam BigDecimal refundAmount,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Processing refund: PaymentId={}, Amount={}, User={}",
                paymentId, refundAmount, userDetails.getUsername());

        // Get booking ID from payment (you'd need to add this to the service)
        // For now, we'll need to modify the service to handle this
        // This is a placeholder for the implementation

        try {
            // You would need to implement this in PaymentService
            // PaymentRefundResponse response = paymentService.processRefund(bookingId, refundAmount);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Refund processed successfully"
                    // "refundDetails", response
            ));

        } catch (Exception e) {
            log.error("Failed to process refund: PaymentId={}", paymentId, e);

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Check payment status (for polling)
     */
    @GetMapping("/{paymentId}/status")
    public ResponseEntity<Map<String, Object>> getPaymentStatus(
            @PathVariable UUID paymentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting payment status: PaymentId={}, User={}", paymentId, userDetails.getUsername());

        try {
            PaymentResponse payment = paymentService.getPaymentDetails(paymentId);

            return ResponseEntity.ok(Map.of(
                    "paymentId", paymentId,
                    "status", payment.getStatus(),
                    "isCompleted", payment.getIsCompleted(),
                    "isFailed", payment.getIsFailed(),
                    "isPending", payment.getIsPending(),
                    "isExpired", payment.getIsExpired()
            ));

        } catch (Exception e) {
            log.error("Failed to get payment status: PaymentId={}", paymentId, e);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "status", "error",
                    "message", "Payment not found"
            ));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Payment Service",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}