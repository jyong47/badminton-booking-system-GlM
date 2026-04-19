package com.badminton.booking.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for error responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private List<ValidationError> validationErrors;
    private Map<String, Object> details;

    /**
     * Create a simple error response
     */
    public static ErrorResponse simple(int status, String error, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Create a validation error response
     */
    public static ErrorResponse validation(int status, String error, String message,
                                         String path, List<ValidationError> validationErrors) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .validationErrors(validationErrors)
                .build();
    }

    /**
     * Create an error response with additional details
     */
    public static ErrorResponse withDetails(int status, String error, String message,
                                          String path, Map<String, Object> details) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .details(details)
                .build();
    }

    /**
     * Nested class for validation errors
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ValidationError {
        private String field;
        private String message;
        private Object rejectedValue;

        /**
         * Create a validation error
         */
        public static ValidationError of(String field, String message, Object rejectedValue) {
            return ValidationError.builder()
                    .field(field)
                    .message(message)
                    .rejectedValue(rejectedValue)
                    .build();
        }

        /**
         * Create a validation error without rejected value
         */
        public static ValidationError of(String field, String message) {
            return ValidationError.builder()
                    .field(field)
                    .message(message)
                    .build();
        }
    }

    /**
     * Predefined error responses for common scenarios
     */
    public static class CommonErrors {

        public static ErrorResponse notFound(String resource, String path) {
            return simple(404, "Not Found", resource + " not found", path);
        }

        public static ErrorResponse badRequest(String message, String path) {
            return simple(400, "Bad Request", message, path);
        }

        public static ErrorResponse unauthorized(String path) {
            return simple(401, "Unauthorized", "Authentication is required", path);
        }

        public static ErrorResponse forbidden(String path) {
            return simple(403, "Forbidden", "You don't have permission to access this resource", path);
        }

        public static ErrorResponse conflict(String message, String path) {
            return simple(409, "Conflict", message, path);
        }

        public static ErrorResponse internalError(String path) {
            return simple(500, "Internal Server Error",
                    "An unexpected error occurred. Please try again later.", path);
        }

        public static ErrorResponse serviceUnavailable(String path) {
            return simple(503, "Service Unavailable",
                    "The service is temporarily unavailable. Please try again later.", path);
        }
    }
}