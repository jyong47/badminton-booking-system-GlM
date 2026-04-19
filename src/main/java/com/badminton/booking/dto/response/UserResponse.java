package com.badminton.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for user details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Statistics (optional)
    private Integer totalBookings;
    private Integer activeBookings;
    private Integer completedBookings;
    private Integer cancelledBookings;

    /**
     * Get the user's display name
     */
    public String getDisplayName() {
        return fullName != null ? fullName : email;
    }

    /**
     * Get the user's phone number display (masked for privacy)
     */
    public String getMaskedPhoneNumber() {
        if (phoneNumber == null || phoneNumber.length() < 4) {
            return "Not provided";
        }

        // Mask all but last 4 digits
        String lastFour = phoneNumber.substring(phoneNumber.length() - 4);
        String masked = "*".repeat(phoneNumber.length() - 4) + lastFour;
        return masked;
    }

    /**
     * Get the user's email display (masked for privacy)
     */
    public String getMaskedEmail() {
        if (email == null || !email.contains("@")) {
            return "Not provided";
        }

        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];

        // Show first 2 characters of username and mask the rest
        String maskedUsername = username.length() > 2
                ? username.substring(0, 2) + "*".repeat(username.length() - 2)
                : username;

        return maskedUsername + "@" + domain;
    }

    /**
     * Get the account status display
     */
    public String getStatusDisplay() {
        return isActive != null && isActive ? "Active" : "Inactive";
    }

    /**
     * Get the member since display
     */
    public String getMemberSinceDisplay() {
        if (createdAt == null) return "Unknown";
        return "Member since " + createdAt.toLocalDate();
    }

    /**
     * Check if user has any bookings
     */
    public boolean hasBookings() {
        return totalBookings != null && totalBookings > 0;
    }

    /**
     * Get the booking success rate
     */
    public Double getBookingSuccessRate() {
        if (totalBookings == null || totalBookings == 0) {
            return 0.0;
        }

        int successfulBookings = (completedBookings != null ? completedBookings : 0);
        return (double) successfulBookings / totalBookings * 100;
    }

    /**
     * Create a minimal user response (for lists)
     */
    public static UserResponse minimal(UUID id, String email, String fullName, Boolean isActive) {
        return UserResponse.builder()
                .id(id)
                .email(email)
                .fullName(fullName)
                .isActive(isActive)
                .build();
    }
}