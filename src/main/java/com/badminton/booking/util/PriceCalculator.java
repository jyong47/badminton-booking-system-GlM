package com.badminton.booking.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Utility class for price calculations
 */
public class PriceCalculator {

    // Default pricing
    public static final BigDecimal DEFAULT_WEEKDAY_PRICE = new BigDecimal("10.00"); // RM10
    public static final BigDecimal DEFAULT_WEEKEND_PRICE = new BigDecimal("15.00"); // RM15

    // Cancellation
    public static final BigDecimal CANCELLATION_FEE_PERCENTAGE = new BigDecimal("0.50"); // 50%

    /**
     * Calculate price for a booking based on court pricing and date
     */
    public static BigDecimal calculatePrice(BigDecimal weekdayPrice, BigDecimal weekendPrice,
                                           LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }

        // Determine which price to use
        BigDecimal hourlyPrice = getHourlyPrice(weekdayPrice, weekendPrice, date);

        // Calculate duration in hours
        double durationHours = DateUtil.calculateDurationInHours(startTime, endTime);

        // Calculate total price
        return hourlyPrice.multiply(new BigDecimal(durationHours))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Get the hourly price for a specific date
     */
    public static BigDecimal getHourlyPrice(BigDecimal weekdayPrice, BigDecimal weekendPrice, LocalDate date) {
        if (date == null) {
            return weekdayPrice != null ? weekdayPrice : DEFAULT_WEEKDAY_PRICE;
        }

        // Use weekend pricing if it's a weekend or public holiday
        if (DateUtil.isWeekendPricing(date)) {
            return weekendPrice != null ? weekendPrice : DEFAULT_WEEKEND_PRICE;
        }

        return weekdayPrice != null ? weekdayPrice : DEFAULT_WEEKDAY_PRICE;
    }

    /**
     * Calculate cancellation fee (50% of total price)
     */
    public static BigDecimal calculateCancellationFee(BigDecimal totalPrice) {
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        return totalPrice.multiply(CANCELLATION_FEE_PERCENTAGE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate refund amount (total price - cancellation fee)
     */
    public static BigDecimal calculateRefundAmount(BigDecimal totalPrice) {
        BigDecimal cancellationFee = calculateCancellationFee(totalPrice);
        return totalPrice.subtract(cancellationFee)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate refund amount given a specific cancellation fee
     */
    public static BigDecimal calculateRefundAmount(BigDecimal totalPrice, BigDecimal cancellationFee) {
        if (totalPrice == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal actualCancellationFee = cancellationFee != null ? cancellationFee : BigDecimal.ZERO;
        return totalPrice.subtract(actualCancellationFee)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate price for multiple hours
     */
    public static BigDecimal calculatePriceForHours(BigDecimal hourlyPrice, int hours) {
        if (hourlyPrice == null || hours <= 0) {
            return BigDecimal.ZERO;
        }

        return hourlyPrice.multiply(new BigDecimal(hours))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate price for multiple hours with date-based pricing
     */
    public static BigDecimal calculatePriceForHours(BigDecimal weekdayPrice, BigDecimal weekendPrice,
                                                   LocalDate date, int hours) {
        BigDecimal hourlyPrice = getHourlyPrice(weekdayPrice, weekendPrice, date);
        return calculatePriceForHours(hourlyPrice, hours);
    }

    /**
     * Check if a price is valid (positive)
     */
    public static boolean isValidPrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Validate weekend pricing is not less than weekday pricing
     */
    public static boolean isValidPricingStructure(BigDecimal weekdayPrice, BigDecimal weekendPrice) {
        if (weekdayPrice == null || weekendPrice == null) {
            return false;
        }

        return weekdayPrice.compareTo(BigDecimal.ZERO) > 0 &&
               weekendPrice.compareTo(BigDecimal.ZERO) > 0 &&
               weekendPrice.compareTo(weekdayPrice) >= 0;
    }

    /**
     * Calculate total price for multiple bookings
     */
    public static BigDecimal calculateTotalPrice(java.util.List<BigDecimal> prices) {
        if (prices == null || prices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return prices.stream()
                .filter(PriceCalculator::isValidPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate discount amount
     */
    public static BigDecimal calculateDiscountAmount(BigDecimal originalPrice, BigDecimal discountPercentage) {
        if (originalPrice == null || discountPercentage == null) {
            return BigDecimal.ZERO;
        }

        return originalPrice.multiply(discountPercentage)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate price after discount
     */
    public static BigDecimal calculatePriceAfterDiscount(BigDecimal originalPrice, BigDecimal discountPercentage) {
        if (originalPrice == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal discountAmount = calculateDiscountAmount(originalPrice, discountPercentage);
        return originalPrice.subtract(discountAmount)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Format price with currency
     */
    public static String formatPrice(BigDecimal price) {
        return formatPrice(price, "RM");
    }

    /**
     * Format price with custom currency
     */
    public static String formatPrice(BigDecimal price, String currency) {
        if (price == null) {
            return currency + "0.00";
        }
        return currency + price.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Format price range
     */
    public static String formatPriceRange(BigDecimal minPrice, BigDecimal maxPrice, String currency) {
        if (minPrice == null || maxPrice == null) {
            return "Price not available";
        }

        if (minPrice.equals(maxPrice)) {
            return formatPrice(minPrice, currency);
        }

        return formatPrice(minPrice, currency) + " - " + formatPrice(maxPrice, currency);
    }

    /**
     * Calculate tax amount (if applicable in the future)
     */
    public static BigDecimal calculateTax(BigDecimal price, BigDecimal taxRate) {
        if (price == null || taxRate == null) {
            return BigDecimal.ZERO;
        }

        return price.multiply(taxRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate price including tax
     */
    public static BigDecimal calculatePriceIncludingTax(BigDecimal price, BigDecimal taxRate) {
        if (price == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal taxAmount = calculateTax(price, taxRate);
        return price.add(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Round price to 2 decimal places (standard for currency)
     */
    public static BigDecimal roundPrice(BigDecimal price) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Compare two prices and return the higher one
     */
    public static BigDecimal maxPrice(BigDecimal price1, BigDecimal price2) {
        if (price1 == null) {
            return price2 != null ? price2 : BigDecimal.ZERO;
        }
        if (price2 == null) {
            return price1;
        }
        return price1.max(price2);
    }

    /**
     * Compare two prices and return the lower one
     */
    public static BigDecimal minPrice(BigDecimal price1, BigDecimal price2) {
        if (price1 == null) {
            return price2 != null ? price2 : BigDecimal.ZERO;
        }
        if (price2 == null) {
            return price1;
        }
        return price1.min(price2);
    }

    /**
     * Calculate average price
     */
    public static BigDecimal calculateAveragePrice(java.util.List<BigDecimal> prices) {
        if (prices == null || prices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        java.util.List<BigDecimal> validPrices = prices.stream()
                .filter(PriceCalculator::isValidPrice)
                .toList();

        if (validPrices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal sum = calculateTotalPrice(validPrices);
        return sum.divide(new BigDecimal(validPrices.size()), 2, RoundingMode.HALF_UP);
    }
}