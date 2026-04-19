package com.badminton.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Court entity representing an individual badminton court within a venue
 */
@Entity
@Table(name = "courts", indexes = {
    @Index(name = "idx_courts_venue_id", columnList = "venue_id"),
    @Index(name = "idx_courts_active", columnList = "is_active"),
    @Index(name = "idx_courts_type", columnList = "court_type"),
    @Index(name = "idx_courts_surface", columnList = "surface_type")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_venue_court_name", columnNames = {"venue_id", "name"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id", nullable = false, foreignKey = @ForeignKey(name = "fk_court_venue"))
    private Venue venue;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "court_type", length = 50)
    private String courtType; // 'indoor', 'outdoor', 'air-conditioned'

    @Column(name = "surface_type", length = 50)
    private String surfaceType; // 'synthetic', 'wood', 'concrete'

    @Column(name = "amenities", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> amenities = Map.of(); // {'lighting': true, 'changing_room': false, 'parking': true}

    @Column(name = "hourly_price_weekday", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal hourlyPriceWeekday = BigDecimal.TEN; // RM10

    @Column(name = "hourly_price_weekend", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal hourlyPriceWeekend = new BigDecimal("15.00"); // RM15

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "court", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();

    /**
     * Get the price for a specific date (weekday or weekend)
     */
    public BigDecimal getPriceForDate(java.time.LocalDate date) {
        if (isWeekend(date)) {
            return hourlyPriceWeekend;
        }
        return hourlyPriceWeekday;
    }

    /**
     * Check if a date is a weekend (Saturday or Sunday)
     */
    private boolean isWeekend(java.time.LocalDate date) {
        java.time.DayOfWeek day = date.getDayOfWeek();
        return day == java.time.DayOfWeek.SATURDAY || day == java.time.DayOfWeek.SUNDAY;
    }

    /**
     * Check if the court is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * Check if the court has a specific amenity
     */
    public boolean hasAmenity(String amenityName) {
        return amenities != null && Boolean.TRUE.equals(amenities.get(amenityName));
    }

    /**
     * Get a specific amenity value
     */
    public Object getAmenity(String amenityName) {
        return amenities != null ? amenities.get(amenityName) : null;
    }

    /**
     * Deactivate the court (soft delete)
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Activate the court
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Get the full court name including venue name
     */
    public String getFullName() {
        if (venue != null) {
            return venue.getName() + " - " + name;
        }
        return name;
    }

    // Standard getters for Lombok @Data replacement
    public UUID getId() { return id; }
    public UUID getCourtId() { return id; }
    public Venue getVenue() { return venue; }
    public String getName() { return name; }
    public String getCourtType() { return courtType; }
    public String getSurfaceType() { return surfaceType; }
    public Map<String, Object> getAmenities() { return amenities; }
    public BigDecimal getHourlyPriceWeekday() { return hourlyPriceWeekday; }
    public BigDecimal getHourlyPriceWeekend() { return hourlyPriceWeekend; }
    public Boolean getIsActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<Booking> getBookings() { return bookings; }

    // Standard setters for Lombok @Data replacement
    public void setId(UUID id) { this.id = id; }
    public void setVenue(Venue venue) { this.venue = venue; }
    public void setName(String name) { this.name = name; }
    public void setCourtType(String courtType) { this.courtType = courtType; }
    public void setSurfaceType(String surfaceType) { this.surfaceType = surfaceType; }
    public void setAmenities(Map<String, Object> amenities) { this.amenities = amenities; }
    public void setHourlyPriceWeekday(BigDecimal hourlyPriceWeekday) { this.hourlyPriceWeekday = hourlyPriceWeekday; }
    public void setHourlyPriceWeekend(BigDecimal hourlyPriceWeekend) { this.hourlyPriceWeekend = hourlyPriceWeekend; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setBookings(List<Booking> bookings) { this.bookings = bookings; }
}