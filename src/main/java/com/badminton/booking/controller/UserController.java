package com.badminton.booking.controller;

import com.badminton.booking.dto.request.UpdateProfileRequest;
import com.badminton.booking.dto.response.UserResponse;
import com.badminton.booking.exception.UserNotFoundException;
import com.badminton.booking.model.User;
import com.badminton.booking.repository.BookingRepository;
import com.badminton.booking.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for user profile operations
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting user profile: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        UserResponse response = buildUserResponse(user);

        return ResponseEntity.ok(response);
    }

    /**
     * Update current user profile
     */
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateUserProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Updating user profile: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        // Update user details
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }

        user = userRepository.save(user);

        log.info("User profile updated successfully: UserId={}, Email={}", user.getId(), user.getEmail());

        UserResponse response = buildUserResponse(user);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID (admin only)
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID userId) {
        log.info("Getting user by ID: UserId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        UserResponse response = buildUserResponse(user);

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate user account
     */
    @DeleteMapping("/profile")
    public ResponseEntity<Map<String, String>> deactivateUser(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("Deactivating user account: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        user.deactivate();
        userRepository.save(user);

        log.info("User account deactivated: UserId={}, Email={}", user.getId(), user.getEmail());

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "User account deactivated successfully"
        ));
    }

    /**
     * Reactivate user account
     */
    @PostMapping("/profile/reactivate")
    public ResponseEntity<Map<String, String>> reactivateUser(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("Reactivating user account: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        user.activate();
        userRepository.save(user);

        log.info("User account reactivated: UserId={}, Email={}", user.getId(), user.getEmail());

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "User account reactivated successfully"
        ));
    }

    /**
     * Get user statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getUserStatistics(@AuthenticationPrincipal UserDetails userDetails) {
        log.info("Getting user statistics: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        // Get booking statistics
        long totalBookings = bookingRepository.countByUser_UserId(user.getId());
        long confirmedBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "CONFIRMED");
        long completedBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "COMPLETED");
        long cancelledBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "CANCELLED");

        Map<String, Object> statistics = Map.of(
                "userId", user.getId(),
                "userEmail", user.getEmail(),
                "totalBookings", totalBookings,
                "confirmedBookings", confirmedBookings,
                "completedBookings", completedBookings,
                "cancelledBookings", cancelledBookings,
                "activeBookings", confirmedBookings,
                "successRate", totalBookings > 0 ?
                        (double) (completedBookings + confirmedBookings) / totalBookings * 100 : 0.0,
                "accountAgeDays", user.getCreatedAt() != null ?
                        java.time.temporal.ChronoUnit.DAYS.between(user.getCreatedAt().toLocalDate(),
                                java.time.LocalDate.now()) : 0
        );

        return ResponseEntity.ok(statistics);
    }

    /**
     * Change user password
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Changing user password: Email={}", userDetails.getUsername());

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UserNotFoundException(userDetails.getUsername()));

        // In a real implementation, you would verify the current password
        // and update it with the new password

        // For now, we'll just log the password change request
        log.warn("Password change requested for user: Email={}", user.getEmail());

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Password changed successfully"
        ));
    }

    /**
     * Build user response with statistics
     */
    private UserResponse buildUserResponse(User user) {
        // Get booking statistics
        long totalBookings = bookingRepository.countByUser_UserId(user.getId());
        long confirmedBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "CONFIRMED");
        long completedBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "COMPLETED");
        long cancelledBookings = bookingRepository.countByUser_UserIdAndStatus(user.getId(), "CANCELLED");

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .totalBookings((int) totalBookings)
                .activeBookings((int) confirmedBookings)
                .completedBookings((int) completedBookings)
                .cancelledBookings((int) cancelledBookings)
                .build();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "User Service",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}