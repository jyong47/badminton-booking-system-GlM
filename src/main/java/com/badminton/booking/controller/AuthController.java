package com.badminton.booking.controller;

import com.badminton.booking.dto.request.UserLoginRequest;
import com.badminton.booking.dto.request.UserRegistrationRequest;
import com.badminton.booking.dto.response.UserResponse;
import com.badminton.booking.exception.UserNotFoundException;
import com.badminton.booking.model.User;
import com.badminton.booking.repository.UserRepository;
import com.badminton.booking.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for authentication operations
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        log.info("Registering new user: Email={}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "status", "error",
                    "message", "Email already registered"
            ));
        }

        // Create new user
        User user = User.builder()
                .id(UUID.randomUUID())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .build();

        user = userRepository.save(user);

        log.info("User registered successfully: UserId={}, Email={}", user.getId(), user.getEmail());

        // Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "status", "success",
                "message", "User registered successfully",
                "user", buildUserResponse(user),
                "token", token,
                "tokenType", "Bearer"
        ));
    }

    /**
     * Authenticate user and return JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticateUser(@Valid @RequestBody UserLoginRequest request) {
        log.info("User login attempt: Email={}", request.getEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Generate JWT token
            String token = jwtTokenProvider.generateToken(authentication.getName());

            // Get user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(authentication.getName());
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new UserNotFoundException(authentication.getName()));

            log.info("User authenticated successfully: Email={}", request.getEmail());

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Login successful",
                    "user", buildUserResponse(user),
                    "token", token,
                    "tokenType", "Bearer"
            ));

        } catch (Exception e) {
            log.error("Authentication failed: Email={}", request.getEmail(), e);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", "error",
                    "message", "Invalid email or password"
            ));
        }
    }

    /**
     * Validate JWT token
     */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = extractToken(authHeader);

            if (token == null || !jwtTokenProvider.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "valid", false,
                        "message", "Invalid or expired token"
                ));
            }

            String username = jwtTokenProvider.getUsernameFromToken(token);
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UserNotFoundException(username));

            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "user", buildUserResponse(user),
                    "message", "Token is valid"
            ));

        } catch (Exception e) {
            log.error("Token validation failed", e);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "valid", false,
                    "message", "Token validation failed"
            ));
        }
    }

    /**
     * Refresh JWT token
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = extractToken(authHeader);

            if (token == null || !jwtTokenProvider.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "status", "error",
                        "message", "Invalid or expired token"
                ));
            }

            String username = jwtTokenProvider.getUsernameFromToken(token);
            String newToken = jwtTokenProvider.generateToken(username);

            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UserNotFoundException(username));

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "token", newToken,
                    "tokenType", "Bearer",
                    "user", buildUserResponse(user)
            ));

        } catch (Exception e) {
            log.error("Token refresh failed", e);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "status", "error",
                    "message", "Token refresh failed"
            ));
        }
    }

    /**
     * Logout user (invalidate token)
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logoutUser(@RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);

        if (token != null) {
            // In a real implementation, you would add the token to a blacklist
            // For now, we'll just log the logout
            String username = jwtTokenProvider.getUsernameFromToken(token);
            log.info("User logout: Email={}", username);
        }

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Logged out successfully"
        ));
    }

    /**
     * Extract token from Authorization header
     */
    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    /**
     * Build user response
     */
    private UserResponse buildUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .totalBookings(0) // Would be calculated from repository
                .activeBookings(0)
                .completedBookings(0)
                .cancelledBookings(0)
                .build();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Authentication Service",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}