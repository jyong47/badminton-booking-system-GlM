package com.badminton.booking.service;

import com.badminton.booking.config.TNGPaymentConfig;
import com.badminton.booking.exception.PaymentException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Client for Touch 'n Go (TNG) eWallet payment API
 */
@Service
@RequiredArgsConstructor
public class TNGPaymentClient {

    private final TNGPaymentConfig.TNGPaymentProperties properties;
    private final ObjectMapper objectMapper;

    private OkHttpClient httpClient;

    /**
     * Initialize HTTP client
     */
    private OkHttpClient getHttpClient() {
        if (httpClient == null) {
            httpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(this::addAuthInterceptor)
                    .addInterceptor(this::loggingInterceptor)
                    .build();
        }
        return httpClient;
    }

    /**
     * Create a payment
     */
    public TNGPaymentResponse createPayment(TNGPaymentRequest request) {
        try {
            String url = properties.getPaymentInitiateEndpoint();
            String jsonBody = objectMapper.writeValueAsString(request);

            log.info("Creating TNG payment: URL={}, Request={}", url, jsonBody);

            Request httpRequest = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                    .build();

            try (Response response = getHttpClient().newCall(httpRequest).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    log.error("TNG payment creation failed: Status={}, Body={}",
                            response.code(), responseBody);
                    throw new PaymentException("Failed to create TNG payment: " + responseBody);
                }

                TNGPaymentResponse tngResponse = objectMapper.readValue(
                        responseBody, TNGPaymentResponse.class);

                log.info("TNG payment created successfully: PaymentReference={}, TransactionId={}",
                        tngResponse.getPaymentReference(), tngResponse.getTransactionId());

                return tngResponse;
            }

        } catch (IOException e) {
            log.error("Error creating TNG payment", e);
            throw new PaymentException("Failed to communicate with TNG payment service", e);
        }
    }

    /**
     * Get payment status
     */
    public TNGPaymentStatusResponse getPaymentStatus(String paymentId) {
        try {
            String url = properties.getPaymentStatusEndpoint(paymentId);

            log.info("Getting TNG payment status: URL={}", url);

            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            try (Response response = getHttpClient().newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    log.error("Failed to get TNG payment status: Status={}, Body={}",
                            response.code(), responseBody);
                    throw new PaymentException("Failed to get payment status: " + responseBody);
                }

                return objectMapper.readValue(responseBody, TNGPaymentStatusResponse.class);
            }

        } catch (IOException e) {
            log.error("Error getting TNG payment status", e);
            throw new PaymentException("Failed to communicate with TNG payment service", e);
        }
    }

    /**
     * Process refund
     */
    public TNGRefundResponse processRefund(String paymentId, BigDecimal amount, String reason) {
        try {
            String url = properties.getRefundEndpoint(paymentId);

            TNGRefundRequest refundRequest = new TNGRefundRequest();
            refundRequest.setAmount(amount);
            refundRequest.setReason(reason);

            String jsonBody = objectMapper.writeValueAsString(refundRequest);

            log.info("Processing TNG refund: URL={}, Amount={}, Reason={}", url, amount, reason);

            Request request = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                    .build();

            try (Response response = getHttpClient().newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";

                if (!response.isSuccessful()) {
                    log.error("TNG refund failed: Status={}, Body={}",
                            response.code(), responseBody);
                    throw new PaymentException("Failed to process refund: " + responseBody);
                }

                return objectMapper.readValue(responseBody, TNGRefundResponse.class);
            }

        } catch (IOException e) {
            log.error("Error processing TNG refund", e);
            throw new PaymentException("Failed to communicate with TNG payment service", e);
        }
    }

    /**
     * Add authentication interceptor
     */
    private Response addAuthInterceptor(Interceptor.Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Add API key and secret to headers
        Request authenticatedRequest = originalRequest.newBuilder()
                .header("X-API-Key", properties.getApiKey())
                .header("X-Merchant-Id", properties.getMerchantId())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        return chain.proceed(authenticatedRequest);
    }

    /**
     * Logging interceptor
     */
    private Response loggingInterceptor(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();

        long startTime = System.currentTimeMillis();
        log.debug("API Request: Method={}, URL={}, Headers={}",
                request.method(), request.url(), request.headers());

        try {
            Response response = chain.proceed(request);
            long duration = System.currentTimeMillis() - startTime;

            log.debug("API Response: Status={}, Duration={}ms, Headers={}",
                    response.code(), duration, response.headers());

            return response;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("API Error: Duration={}ms, Error={}", duration, e.getMessage());
            throw e;
        }
    }

    /**
     * TNG Payment Request
     */
    public static class TNGPaymentRequest {
        private String merchantId;
        private String orderId;
        private BigDecimal amount;
        private String currency;
        private String description;
        private String returnUrl;
        private String callbackUrl;
        private String cancelUrl;
        private Map<String, Object> metadata;

        // Getters and Setters
        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getReturnUrl() {
            return returnUrl;
        }

        public void setReturnUrl(String returnUrl) {
            this.returnUrl = returnUrl;
        }

        public String getCallbackUrl() {
            return callbackUrl;
        }

        public void setCallbackUrl(String callbackUrl) {
            this.callbackUrl = callbackUrl;
        }

        public String getCancelUrl() {
            return cancelUrl;
        }

        public void setCancelUrl(String cancelUrl) {
            this.cancelUrl = cancelUrl;
        }

        public Map<String, Object> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, Object> metadata) {
            this.metadata = metadata;
        }
    }

    /**
     * TNG Payment Response
     */
    public static class TNGPaymentResponse {
        private String paymentReference;
        private String transactionId;
        private String paymentUrl;
        private String qrCode;
        private String status;
        private LocalDateTime expiresAt;

        // Getters and Setters
        public String getPaymentReference() {
            return paymentReference;
        }

        public void setPaymentReference(String paymentReference) {
            this.paymentReference = paymentReference;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public String getPaymentUrl() {
            return paymentUrl;
        }

        public void setPaymentUrl(String paymentUrl) {
            this.paymentUrl = paymentUrl;
        }

        public String getQrCode() {
            return qrCode;
        }

        public void setQrCode(String qrCode) {
            this.qrCode = qrCode;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getExpiresAt() {
            return expiresAt;
        }

        public void setExpiresAt(LocalDateTime expiresAt) {
            this.expiresAt = expiresAt;
        }
    }

    /**
     * TNG Payment Status Response
     */
    public static class TNGPaymentStatusResponse {
        private String paymentReference;
        private String transactionId;
        private String status;
        private BigDecimal amount;
        private String currency;
        private LocalDateTime completedAt;
        private Map<String, Object> metadata;

        // Getters and Setters
        public String getPaymentReference() {
            return paymentReference;
        }

        public void setPaymentReference(String paymentReference) {
            this.paymentReference = paymentReference;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public LocalDateTime getCompletedAt() {
            return completedAt;
        }

        public void setCompletedAt(LocalDateTime completedAt) {
            this.completedAt = completedAt;
        }

        public Map<String, Object> getMetadata() {
            return metadata;
        }

        public void setMetadata(Map<String, Object> metadata) {
            this.metadata = metadata;
        }
    }

    /**
     * TNG Refund Request
     */
    public static class TNGRefundRequest {
        private BigDecimal amount;
        private String reason;

        // Getters and Setters
        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    /**
     * TNG Refund Response
     */
    public static class TNGRefundResponse {
        private String refundReference;
        private String transactionId;
        private String status;
        private BigDecimal refundAmount;
        private String currency;
        private LocalDateTime processedAt;

        // Getters and Setters
        public String getRefundReference() {
            return refundReference;
        }

        public void setRefundReference(String refundReference) {
            this.refundReference = refundReference;
        }

        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getRefundAmount() {
            return refundAmount;
        }

        public void setRefundAmount(BigDecimal refundAmount) {
            this.refundAmount = refundAmount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public LocalDateTime getProcessedAt() {
            return processedAt;
        }

        public void setProcessedAt(LocalDateTime processedAt) {
            this.processedAt = processedAt;
        }
    }
}