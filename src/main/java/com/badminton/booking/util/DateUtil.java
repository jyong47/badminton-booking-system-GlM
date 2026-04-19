package com.badminton.booking.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations
 */
public class DateUtil {

    // Operating hours
    public static final LocalTime OPENING_TIME = LocalTime.of(8, 0); // 8:00 AM
    public static final LocalTime CLOSING_TIME = LocalTime.of(22, 0); // 10:00 PM

    // Booking rules
    public static final int MAX_ADVANCE_BOOKING_DAYS = 14; // 2 weeks
    public static final int MIN_ADVANCE_BOOKING_HOURS = 1; // Minimum 1 hour in advance
    public static final int CANCELLATION_HOURS_BEFORE = 24; // Must cancel 24 hours before

    /**
     * Check if a date is a weekend (Saturday or Sunday)
     */
    public static boolean isWeekend(LocalDate date) {
        if (date == null) {
            return false;
        }
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    /**
     * Check if a date is a weekday
     */
    public static boolean isWeekday(LocalDate date) {
        return !isWeekend(date);
    }

    /**
     * Check if a date is a public holiday in Malaysia
     * This is a placeholder - you would need to implement actual holiday checking
     */
    public static boolean isPublicHoliday(LocalDate date) {
        // TODO: Implement actual public holiday checking
        // For now, return false
        return false;
    }

    /**
     * Check if a date should have weekend pricing (weekend or public holiday)
     */
    public static boolean isWeekendPricing(LocalDate date) {
        return isWeekend(date) || isPublicHoliday(date);
    }

    /**
     * Check if a booking date is within the advance booking limit
     */
    public static boolean isWithinAdvanceBookingLimit(LocalDate bookingDate) {
        if (bookingDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(MAX_ADVANCE_BOOKING_DAYS);

        return !bookingDate.isBefore(today) && !bookingDate.isAfter(maxDate);
    }

    /**
     * Check if a booking time is at least the minimum advance hours
     */
    public static boolean isWithinMinimumAdvanceHours(LocalDateTime bookingDateTime) {
        if (bookingDateTime == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        long hoursUntilBooking = ChronoUnit.HOURS.between(now, bookingDateTime);

        return hoursUntilBooking >= MIN_ADVANCE_BOOKING_HOURS;
    }

    /**
     * Check if cancellation is allowed based on time before booking
     */
    public static boolean isCancellationAllowed(LocalDateTime bookingDateTime) {
        if (bookingDateTime == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        long hoursUntilBooking = ChronoUnit.HOURS.between(now, bookingDateTime);

        return hoursUntilBooking >= CANCELLATION_HOURS_BEFORE;
    }

    /**
     * Calculate hours until a booking
     */
    public static long getHoursUntilBooking(LocalDateTime bookingDateTime) {
        if (bookingDateTime == null) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        return ChronoUnit.HOURS.between(now, bookingDateTime);
    }

    /**
     * Calculate days until a date
     */
    public static long getDaysUntilDate(LocalDate targetDate) {
        if (targetDate == null) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, targetDate);
    }

    /**
     * Check if a time is within operating hours
     */
    public static boolean isWithinOperatingHours(LocalTime time) {
        if (time == null) {
            return false;
        }
        return !time.isBefore(OPENING_TIME) && !time.isAfter(CLOSING_TIME);
    }

    /**
     * Check if a time range is within operating hours
     */
    public static boolean isTimeRangeWithinOperatingHours(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        return isWithinOperatingHours(startTime) && isWithinOperatingHours(endTime);
    }

    /**
     * Validate booking time range
     */
    public static boolean isValidBookingTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }

        // Check within operating hours
        if (!isTimeRangeWithinOperatingHours(startTime, endTime)) {
            return false;
        }

        // Check valid duration
        return endTime.isAfter(startTime);
    }

    /**
     * Calculate duration between two times in hours
     */
    public static double calculateDurationInHours(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(startTime, endTime) / 60.0;
    }

    /**
     * Calculate duration between two times in minutes
     */
    public static long calculateDurationInMinutes(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(startTime, endTime);
    }

    /**
     * Check if a booking date is in the past
     */
    public static boolean isPastDate(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isBefore(LocalDate.now());
    }

    /**
     * Check if a booking date is today
     */
    public static boolean isToday(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isEqual(LocalDate.now());
    }

    /**
     * Check if a booking date is in the future
     */
    public static boolean isFutureDate(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isAfter(LocalDate.now());
    }

    /**
     * Get the next available booking date (today or tomorrow if today is past operating hours)
     */
    public static LocalDate getNextAvailableBookingDate() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // If it's past closing time, next available date is tomorrow
        if (now.isAfter(CLOSING_TIME)) {
            return today.plusDays(1);
        }

        return today;
    }

    /**
     * Get the maximum allowed booking date
     */
    public static LocalDate getMaxBookingDate() {
        return LocalDate.now().plusDays(MAX_ADVANCE_BOOKING_DAYS);
    }

    /**
     * Format a date range for display
     */
    public static String formatDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            return "Invalid date";
        }

        if (endDate == null || startDate.isEqual(endDate)) {
            return startDate.toString();
        }

        return startDate + " to " + endDate;
    }

    /**
     * Format a time range for display
     */
    public static String formatTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return "Invalid time";
        }
        return startTime + " - " + endTime;
    }

    /**
     * Check if two time ranges overlap
     */
    public static boolean doTimeRangesOverlap(LocalTime start1, LocalTime end1,
                                               LocalTime start2, LocalTime end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    /**
     * Round time to nearest hour
     */
    public static LocalTime roundToNearestHour(LocalTime time) {
        if (time == null) {
            return null;
        }

        int minutes = time.getMinute();
        if (minutes < 30) {
            return time.withMinute(0).withSecond(0).withNano(0);
        } else {
            return time.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        }
    }

    /**
     * Get the day of week as a string
     */
    public static String getDayOfWeekString(LocalDate date) {
        if (date == null) {
            return "Unknown";
        }
        return date.getDayOfWeek().toString();
    }

    /**
     * Check if a datetime is within a business day (operating hours)
     */
    public static boolean isWithinBusinessDay(LocalDateTime dateTime) {
        if (dateTime == null) {
            return false;
        }
        return isWithinOperatingHours(dateTime.toTime());
    }
}