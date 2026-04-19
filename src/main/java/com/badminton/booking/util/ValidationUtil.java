package com.badminton.booking.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Utility class for common validations
 */
public class ValidationUtil {

    // Email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // Phone number regex pattern (international format)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,20}$");

    // Postal code pattern (Malaysia: 5-6 digits)
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile("^\\d{5,6}$");

    // Password requirements
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 128;

    // Name requirements
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 100;

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate phone number format
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return true; // Phone number is optional
        }
        return PHONE_PATTERN.matcher(phoneNumber.trim()).matches();
    }

    /**
     * Validate postal code format (Malaysia)
     */
    public static boolean isValidPostalCode(String postalCode) {
        if (postalCode == null || postalCode.trim().isEmpty()) {
            return false;
        }
        return POSTAL_CODE_PATTERN.matcher(postalCode.trim()).matches();
    }

    /**
     * Validate password strength
     * Requirements: At least 8 characters, contains uppercase, lowercase, and digit
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }

        return hasUppercase && hasLowercase && hasDigit;
    }

    /**
     * Validate name (not empty, reasonable length)
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        String trimmedName = name.trim();
        return trimmedName.length() >= MIN_NAME_LENGTH && trimmedName.length() <= MAX_NAME_LENGTH;
    }

    /**
     * Validate UUID format
     */
    public static boolean isValidUUID(String uuid) {
        if (uuid == null || uuid.trim().isEmpty()) {
            return false;
        }

        try {
            UUID.fromString(uuid.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validate date string format (YYYY-MM-DD)
     */
    public static boolean isValidDateString(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) {
            return false;
        }

        try {
            LocalDate.parse(dateString.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Validate time string format (HH:MM)
     */
    public static boolean isValidTimeString(String timeString) {
        if (timeString == null || timeString.trim().isEmpty()) {
            return false;
        }

        try {
            LocalTime.parse(timeString.trim(), DateTimeFormatter.ISO_LOCAL_TIME);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Validate collection is not null and not empty
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return collection != null && !collection.isEmpty();
    }

    /**
     * Validate string is not null and not blank
     */
    public static boolean isNotBlank(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Validate number is positive
     */
    public static boolean isPositive(Number number) {
        return number != null && number.doubleValue() > 0;
    }

    /**
     * Validate number is non-negative
     */
    public static boolean isNonNegative(Number number) {
        return number != null && number.doubleValue() >= 0;
    }

    /**
     * Validate number is within range (inclusive)
     */
    public static boolean isInRange(Number number, double min, double max) {
        if (number == null) {
            return false;
        }

        double value = number.doubleValue();
        return value >= min && value <= max;
    }

    /**
     * Validate booking date is valid
     */
    public static boolean isValidBookingDate(LocalDate date) {
        if (date == null) {
            return false;
        }

        // Must be in the future (or today if within operating hours)
        LocalDate today = LocalDate.now();
        return !date.isBefore(today);
    }

    /**
     * Validate booking time is valid
     */
    public static boolean isValidBookingTime(LocalTime time) {
        if (time == null) {
            return false;
        }

        // Must be within operating hours (8AM - 10PM)
        return DateUtil.isWithinOperatingHours(time);
    }

    /**
     * Validate booking time range
     */
    public static boolean isValidBookingTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }

        // Both times must be valid
        if (!isValidBookingTime(startTime) || !isValidBookingTime(endTime)) {
            return false;
        }

        // End time must be after start time
        return endTime.isAfter(startTime);
    }

    /**
     * Validate booking is within advance booking limit
     */
    public static boolean isValidAdvanceBooking(LocalDate date) {
        if (date == null) {
            return false;
        }

        return DateUtil.isWithinAdvanceBookingLimit(date);
    }

    /**
     * Validate booking meets minimum advance hours requirement
     */
    public static boolean isValidMinimumAdvance(java.time.LocalDateTime bookingDateTime) {
        if (bookingDateTime == null) {
            return false;
        }

        return DateUtil.isWithinMinimumAdvanceHours(bookingDateTime);
    }

    /**
     * Validate price is valid
     */
    public static boolean isValidPrice(java.math.BigDecimal price) {
        return price != null && price.compareTo(java.math.BigDecimal.ZERO) > 0;
    }

    /**
     * Validate percentage (0-100)
     */
    public static boolean isValidPercentage(Number percentage) {
        return isInRange(percentage, 0, 100);
    }

    /**
     * Validate URL format
     */
    public static boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        try {
            new java.net.URL(url.trim()).toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Sanitize string input (remove leading/trailing whitespace)
     */
    public static String sanitizeString(String input) {
        if (input == null) {
            return null;
        }
        return input.trim();
    }

    /**
     * Validate Malaysian phone number format
     */
    public static boolean isValidMalaysianPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return true; // Optional
        }

        String trimmed = phoneNumber.trim().replaceAll("[\\s-]", "");

        // Malaysian numbers: 01xxxxxxxx (10-11 digits)
        Pattern malaysiaPattern = Pattern.compile("^01[0-9]{8,9}$");
        return malaysiaPattern.matcher(trimmed).matches();
    }

    /**
     * Check if string contains only alphanumeric characters
     */
    public static boolean isAlphanumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        return str.matches("^[a-zA-Z0-9]+$");
    }

    /**
     * Check if string contains only letters
     */
    public static boolean isAlphabetic(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        return str.matches("^[a-zA-Z\\s]+$");
    }

    /**
     * Validate booking notes length
     */
    public static boolean isValidBookingNotes(String notes) {
        if (notes == null) {
            return true; // Notes are optional
        }

        // Max 500 characters
        return notes.length() <= 500;
    }

    /**
     * Validate cancellation reason
     */
    public static boolean isValidCancellationReason(String reason) {
        return isNotBlank(reason) && reason.length() >= 5 && reason.length() <= 500;
    }

    /**
     * Validate search parameters
     */
    public static boolean isValidSearchParams(String searchTerm, Integer page, Integer size) {
        // Search term is optional, page and size must be positive
        return (searchTerm == null || searchTerm.length() <= 200) &&
               (page == null || page >= 0) &&
               (size == null || (size > 0 && size <= 100));
    }

    /**
     * Validate latitude
     */
    public static boolean isValidLatitude(Double latitude) {
        return latitude != null && latitude >= -90 && latitude <= 90;
    }

    /**
     * Validate longitude
     */
    public static boolean isValidLongitude(Double longitude) {
        return longitude != null && longitude >= -180 && longitude <= 180;
    }

    /**
     * Validate geographic coordinates
     */
    public static boolean isValidCoordinates(Double latitude, Double longitude) {
        return isValidLatitude(latitude) && isValidLongitude(longitude);
    }

    /**
     * Validate booking status
     */
    public static boolean isValidBookingStatus(String status) {
        if (status == null) {
            return false;
        }

        return switch (status.toUpperCase()) {
            case "PENDING", "PENDING_PAYMENT", "CONFIRMED", "CANCELLED", "COMPLETED", "FAILED" -> true;
            default -> false;
        };
    }

    /**
     * Validate payment status
     */
    public static boolean isValidPaymentStatus(String status) {
        if (status == null) {
            return false;
        }

        return switch (status.toUpperCase()) {
            case "PENDING", "PROCESSING", "COMPLETED", "FAILED", "REFUNDED" -> true;
            default -> false;
        };
    }

    /**
     * Validate payment method
     */
    public static boolean isValidPaymentMethod(String method) {
        if (method == null) {
            return false;
        }

        return switch (method.toUpperCase()) {
            case "TNG_EWALLET", "CREDIT_CARD", "DEBIT_CARD", "ONLINE_BANKING" -> true;
            default -> false;
        };
    }
}