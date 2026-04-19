package com.badminton.booking.security;

import com.badminton.booking.exception.UserNotFoundException;
import com.badminton.booking.model.User;
import com.badminton.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/**
 * User Details Service Implementation for loading user from database
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details: Username={}", username);

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + username));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("User account is not active: " + username);
        }

        log.debug("User loaded successfully: UserId={}, Username={}", user.getId(), username);

        return new CustomUserDetails(user);
    }

    /**
     * Load user by ID
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(UUID userId) {
        log.debug("Loading user details by ID: UserId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("User account is not active: " + userId);
        }

        return new CustomUserDetails(user);
    }

    /**
     * Custom User Details implementation
     */
    public static class CustomUserDetails implements UserDetails {

        private final User user;

        public CustomUserDetails(User user) {
            this.user = user;
        }

        @Override
        public Collection<org.springframework.security.core.GrantedAuthority> getAuthorities() {
            // For now, all users have the same authorities
            // In a real implementation, you might have roles and permissions
            Collection<org.springframework.security.core.GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(() -> "ROLE_USER");
            return authorities;
        }

        @Override
        public String getPassword() {
            return user.getPasswordHash();
        }

        @Override
        public String getUsername() {
            return user.getEmail();
        }

        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return user.isActive();
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return user.isActive();
        }

        /**
         * Get the user entity
         */
        public User getUser() {
            return user;
        }

        /**
         * Get user ID
         */
        public UUID getUserId() {
            return user.getId();
        }

        /**
         * Get user full name
         */
        public String getFullName() {
            return user.getFullName();
        }
    }
}