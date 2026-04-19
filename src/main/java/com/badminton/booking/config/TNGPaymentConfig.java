package com.badminton.booking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration for Touch 'n Go (TNG) payment integration
 */
@Configuration
public class TNGPaymentConfig {

    /**
     * TNG payment properties
     */
    @Bean
    @ConfigurationProperties(prefix = "app.payment.tng")
    public TNGPaymentProperties tngPaymentProperties() {
        return new TNGPaymentProperties();
    }

    /**
     * TNG Payment properties class
     */
    public static class TNGPaymentProperties {
        private String apiUrl = "https://api.tng.com.my";
        private String merchantId;
        private String apiKey;
        private String secretKey;
        private String webhookUrl;
        private Duration paymentTimeout = Duration.ofMinutes(30);
        private boolean enabled = true;
        private boolean sandbox = true;

        // Getters and Setters
        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }

        public String getMerchantId() {
            return merchantId;
        }

        public void setMerchantId(String merchantId) {
            this.merchantId = merchantId;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public String getWebhookUrl() {
            return webhookUrl;
        }

        public void setWebhookUrl(String webhookUrl) {
            this.webhookUrl = webhookUrl;
        }

        public Duration getPaymentTimeout() {
            return paymentTimeout;
        }

        public void setPaymentTimeout(Duration paymentTimeout) {
            this.paymentTimeout = paymentTimeout;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isSandbox() {
            return sandbox;
        }

        public void setSandbox(boolean sandbox) {
            this.sandbox = sandbox;
        }

        /**
         * Get the full payment URL based on environment
         */
        public String getPaymentUrl() {
            return sandbox ? apiUrl + "/sandbox" : apiUrl;
        }

        /**
         * Get the payment initiation endpoint
         */
        public String getPaymentInitiateEndpoint() {
            return getPaymentUrl() + "/v1/payments";
        }

        /**
         * Get the payment status endpoint
         */
        public String getPaymentStatusEndpoint(String paymentId) {
            return getPaymentUrl() + "/v1/payments/" + paymentId;
        }

        /**
         * Get the refund endpoint
         */
        public String getRefundEndpoint(String paymentId) {
            return getPaymentUrl() + "/v1/payments/" + paymentId + "/refund";
        }

        /**
         * Check if configuration is valid
         */
        public boolean isValid() {
            return enabled &&
                   merchantId != null && !merchantId.isEmpty() &&
                   apiKey != null && !apiKey.isEmpty() &&
                   secretKey != null && !secretKey.isEmpty() &&
                   webhookUrl != null && !webhookUrl.isEmpty();
        }
    }

    /**
     * Payment method constants
     */
    public static class PaymentMethods {
        public static final String TNG_EWALLET = "TNG_EWALLET";
        public static final String CREDIT_CARD = "CREDIT_CARD";
        public static final String DEBIT_CARD = "DEBIT_CARD";
        public static final String ONLINE_BANKING = "ONLINE_BANKING";
    }

    /**
     * Payment status constants
     */
    public static class PaymentStatus {
        public static final String PENDING = "PENDING";
        public static final String PROCESSING = "PROCESSING";
        public static final String COMPLETED = "COMPLETED";
        public static final String FAILED = "FAILED";
        public static final String REFUNDED = "REFUNDED";
        public static final String EXPIRED = "EXPIRED";
    }

    /**
     * Currency constants
     */
    public static class Currency {
        public static final String MYR = "MYR";
    }
}