package com.badminton.booking.service;

import com.badminton.booking.exception.ResourceAlreadyBookedException;
import com.badminton.booking.model.Booking;
import com.badminton.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service for managing court availability with Redis caching and distributed locking
 */
@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private static final Logger log = LoggerFactory.getLogger(AvailabilityService.class);

    private final RedisTemplate<String, Object> redisTemplate;
    private final BookingRepository bookingRepository;

    // Redis key patterns
    private static final String AVAILABILITY_CACHE_KEY = "court:availability:%s:%s";
    private static final String BOOKING_LOCK_KEY = "booking:lock:%s:%s:%s";
    private static final String SEARCH_CACHE_KEY = "search:results:%s";

    // TTL settings
    private static final long AVAILABILITY_CACHE_TTL_MINUTES = 5;
    private static final long BOOKING_LOCK_TTL_MINUTES = 10;
    private static final long SEARCH_CACHE_TTL_MINUTES = 2;

    // Booking status that blocks time slots
    private static final List<String> BLOCKING_STATUSES = List.of(
            Booking.STATUS_PENDING,
            Booking.STATUS_PENDING_PAYMENT,
            Booking.STATUS_CONFIRMED
    );

    /**
     * Get court availability for a specific date
     */
    public Map<LocalTime, Boolean> getAvailability(UUID courtId, LocalDate date) {
        String cacheKey = String.format(AVAILABILITY_CACHE_KEY, courtId, date);

        try {
            // Try to get from cache first
            Map<Object, Object> cachedAvailability = redisTemplate.opsForHash().entries(cacheKey);

            if (!cachedAvailability.isEmpty()) {
                log.debug("Cache hit for court availability: courtId={}, date={}", courtId, date);
                return convertToTimeMap(cachedAvailability);
            }

            // Cache miss - load from database
            log.debug("Cache miss for court availability: courtId={}, date={}", courtId, date);
            Map<LocalTime, Boolean> availability = loadAvailabilityFromDatabase(courtId, date);

            // Populate cache
            if (availability != null && !availability.isEmpty()) {
                Map<String, String> redisMap = convertToRedisMap(availability);
                redisTemplate.opsForHash().putAll(cacheKey, redisMap);
                redisTemplate.expire(cacheKey, AVAILABILITY_CACHE_TTL_MINUTES, TimeUnit.MINUTES);
                log.debug("Populated cache for court availability: courtId={}, date={}, slots={}",
                        courtId, date, availability.size());
            }

            return availability;

        } catch (Exception e) {
            log.error("Error getting availability from cache, falling back to database: courtId={}, date={}",
                    courtId, date, e);
            return loadAvailabilityFromDatabase(courtId, date);
        }
    }

    /**
     * Check availability and acquire distributed lock for a time slot
     * Returns true if slot is available and lock is acquired, false otherwise
     */
    @Transactional
    public boolean checkAndLockAvailability(UUID courtId, LocalDate date,
                                           LocalTime startTime, LocalTime endTime) {
        // Validate time range
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Invalid time range");
        }

        // Check for overlapping bookings in database
        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookingsWithLock(
                courtId, date, startTime, endTime, BLOCKING_STATUSES);

        if (!overlappingBookings.isEmpty()) {
            log.warn("Time slot already booked: courtId={}, date={}, startTime={}, endTime={}",
                    courtId, date, startTime, endTime);
            throw new ResourceAlreadyBookedException(
                    "Court", courtId,
                    date + " " + startTime + "-" + endTime
            );
        }

        // Try to acquire Redis distributed lock for each hour slot
        boolean allLocksAcquired = true;
        List<String> acquiredLocks = new ArrayList<>();

        try {
            // Generate time slots (hourly)
            List<LocalTime> timeSlots = generateHourlySlots(startTime, endTime);

            for (LocalTime slot : timeSlots) {
                String lockKey = String.format(BOOKING_LOCK_KEY, courtId, date, slot);
                Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(
                        lockKey, "locked", BOOKING_LOCK_TTL_MINUTES, TimeUnit.MINUTES);

                if (Boolean.TRUE.equals(lockAcquired)) {
                    acquiredLocks.add(lockKey);
                    log.debug("Acquired lock for slot: {}", lockKey);
                } else {
                    log.warn("Failed to acquire lock for slot: {}", lockKey);
                    allLocksAcquired = false;
                    break;
                }
            }

            if (!allLocksAcquired) {
                // Release all acquired locks
                releaseLocks(acquiredLocks);
                throw new ResourceAlreadyBookedException(
                        "Court", courtId,
                        date + " " + startTime + "-" + endTime + " (concurrent booking)"
                );
            }

            log.info("Successfully acquired all locks for booking: courtId={}, date={}, startTime={}, endTime={}",
                    courtId, date, startTime, endTime);
            return true;

        } catch (Exception e) {
            log.error("Error acquiring locks: courtId={}, date={}, startTime={}, endTime={}",
                    courtId, date, startTime, endTime, e);
            releaseLocks(acquiredLocks);
            throw e;
        }
    }

    /**
     * Release distributed locks for a time slot
     */
    public void releaseAvailabilityLock(UUID courtId, LocalDate date,
                                       LocalTime startTime, LocalTime endTime) {
        try {
            List<LocalTime> timeSlots = generateHourlySlots(startTime, endTime);
            List<String> lockKeys = timeSlots.stream()
                    .map(slot -> String.format(BOOKING_LOCK_KEY, courtId, date, slot))
                    .toList();

            releaseLocks(lockKeys);

            log.info("Released locks for booking: courtId={}, date={}, startTime={}, endTime={}",
                    courtId, date, startTime, endTime);

        } catch (Exception e) {
            log.error("Error releasing locks: courtId={}, date={}, startTime={}, endTime={}",
                    courtId, date, startTime, endTime, e);
        }
    }

    /**
     * Invalidate availability cache for a court and date
     */
    public void invalidateAvailabilityCache(UUID courtId, LocalDate date) {
        try {
            String cacheKey = String.format(AVAILABILITY_CACHE_KEY, courtId, date);
            Boolean deleted = redisTemplate.delete(cacheKey);

            if (Boolean.TRUE.equals(deleted)) {
                log.debug("Invalidated availability cache: courtId={}, date={}", courtId, date);
            }

        } catch (Exception e) {
            log.error("Error invalidating availability cache: courtId={}, date={}", courtId, date, e);
        }
    }

    /**
     * Invalidate search results cache
     */
    public void invalidateSearchCache() {
        try {
            // This is a simplified approach - in production, you might want to track specific cache keys
            Set<String> keys = redisTemplate.keys(SEARCH_CACHE_KEY.replace("%s", "*"));

            if (keys != null && !keys.isEmpty()) {
                Long deleted = redisTemplate.delete(keys);
                log.debug("Invalidated {} search cache entries", deleted);
            }

        } catch (Exception e) {
            log.error("Error invalidating search cache", e);
        }
    }

    /**
     * Load availability from database
     */
    private Map<LocalTime, Boolean> loadAvailabilityFromDatabase(UUID courtId, LocalDate date) {
        Map<LocalTime, Boolean> availability = new HashMap<>();

        // Generate all possible time slots (hourly from 8 AM to 10 PM)
        List<LocalTime> allSlots = generateAllTimeSlots();

        // Initialize all slots as available
        for (LocalTime slot : allSlots) {
            availability.put(slot, true);
        }

        // Get booked slots for the date
        List<Booking> bookings = bookingRepository.findByCourtIdAndDate(courtId, date);

        // Mark booked slots as unavailable
        for (Booking booking : bookings) {
            if (BLOCKING_STATUSES.contains(booking.getStatus())) {
                List<LocalTime> bookedSlots = generateHourlySlots(booking.getStartTime(), booking.getEndTime());
                for (LocalTime slot : bookedSlots) {
                    availability.put(slot, false);
                }
            }
        }

        log.debug("Loaded availability from database: courtId={}, date={}, availableSlots={}",
                courtId, date, availability.values().stream().filter(Boolean::booleanValue).count());

        return availability;
    }

    /**
     * Generate all possible hourly time slots (8 AM to 10 PM)
     */
    private List<LocalTime> generateAllTimeSlots() {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime currentTime = LocalTime.of(8, 0); // 8 AM
        LocalTime endTime = LocalTime.of(22, 0); // 10 PM

        while (currentTime.isBefore(endTime)) {
            slots.add(currentTime);
            currentTime = currentTime.plusHours(1);
        }

        return slots;
    }

    /**
     * Generate hourly slots for a time range
     */
    private List<LocalTime> generateHourlySlots(LocalTime startTime, LocalTime endTime) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime currentTime = startTime.truncatedTo(java.time.temporal.ChronoUnit.HOURS);

        while (currentTime.isBefore(endTime)) {
            slots.add(currentTime);
            currentTime = currentTime.plusHours(1);
        }

        return slots;
    }

    /**
     * Convert Redis hash map to time availability map
     */
    private Map<LocalTime, Boolean> convertToTimeMap(Map<Object, Object> redisMap) {
        Map<LocalTime, Boolean> availability = new HashMap<>();

        for (Map.Entry<Object, Object> entry : redisMap.entrySet()) {
            try {
                LocalTime time = LocalTime.parse(entry.getKey().toString());
                Boolean isAvailable = Boolean.parseBoolean(entry.getValue().toString());
                availability.put(time, isAvailable);
            } catch (Exception e) {
                log.warn("Error parsing cache entry: {}", entry, e);
            }
        }

        return availability;
    }

    /**
     * Convert time availability map to Redis hash map
     */
    private Map<String, String> convertToRedisMap(Map<LocalTime, Boolean> availability) {
        return availability.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().format(DateTimeFormatter.ISO_LOCAL_TIME),
                        entry -> entry.getValue().toString()
                ));
    }

    /**
     * Release multiple locks
     */
    private void releaseLocks(List<String> lockKeys) {
        if (lockKeys == null || lockKeys.isEmpty()) {
            return;
        }

        try {
            Long deleted = redisTemplate.delete(lockKeys);
            log.debug("Released {} locks", deleted);
        } catch (Exception e) {
            log.error("Error releasing locks: {}", lockKeys, e);
        }
    }

    /**
     * Check if a specific time slot is available
     */
    public boolean isSlotAvailable(UUID courtId, LocalDate date, LocalTime time) {
        Map<LocalTime, Boolean> availability = getAvailability(courtId, date);
        return availability.getOrDefault(time, false);
    }

    /**
     * Get available time slots as a list
     */
    public List<LocalTime> getAvailableTimeSlots(UUID courtId, LocalDate date) {
        Map<LocalTime, Boolean> availability = getAvailability(courtId, date);
        return availability.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    /**
     * Get booked time slots as a list
     */
    public List<LocalTime> getBookedTimeSlots(UUID courtId, LocalDate date) {
        Map<LocalTime, Boolean> availability = getAvailability(courtId, date);
        return availability.entrySet().stream()
                .filter(entry -> !entry.getValue())
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }

    /**
     * Get availability statistics for a court and date
     */
    public Map<String, Object> getAvailabilityStatistics(UUID courtId, LocalDate date) {
        Map<LocalTime, Boolean> availability = getAvailability(courtId, date);

        long totalSlots = availability.size();
        long availableSlots = availability.values().stream().filter(Boolean::booleanValue).count();
        long bookedSlots = totalSlots - availableSlots;
        double availabilityPercentage = totalSlots > 0 ? (double) availableSlots / totalSlots * 100 : 0;

        return Map.of(
                "courtId", courtId,
                "date", date,
                "totalSlots", totalSlots,
                "availableSlots", availableSlots,
                "bookedSlots", bookedSlots,
                "availabilityPercentage", availabilityPercentage
        );
    }

    /**
     * Clear all availability cache (use with caution)
     */
    public void clearAllAvailabilityCache() {
        try {
            Set<String> keys = redisTemplate.keys("court:availability:*");

            if (keys != null && !keys.isEmpty()) {
                Long deleted = redisTemplate.delete(keys);
                log.warn("Cleared all availability cache: {} entries deleted", deleted);
            }

        } catch (Exception e) {
            log.error("Error clearing availability cache", e);
        }
    }
}