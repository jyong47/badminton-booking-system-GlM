package com.badminton.booking.repository;

import com.badminton.booking.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Venue entity
 */
@Repository
public interface VenueRepository extends JpaRepository<Venue, UUID>, JpaSpecificationExecutor<Venue> {

    /**
     * Find venue by name
     */
    Optional<Venue> findByName(String name);

    /**
     * Find venues by postal code
     */
    List<Venue> findByPostalCode(String postalCode);

    /**
     * Find venues by city
     */
    List<Venue> findByCity(String city);

    /**
     * Find venues by city and active status
     */
    List<Venue> findByCityAndIsActiveTrue(String city);

    /**
     * Find venues by postal code and active status
     */
    List<Venue> findByPostalCodeAndIsActiveTrue(String postalCode);

    /**
     * Find active venues by name containing (case-insensitive)
     */
    List<Venue> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);

    /**
     * Find all active venues
     */
    List<Venue> findByIsActiveTrue();

    /**
     * Find venue by ID and active status
     */
    Optional<Venue> findByIdAndIsActiveTrue(UUID id);

    /**
     * Search venues by location (postal code or city)
     */
    @Query("SELECT v FROM Venue v WHERE " +
           "(v.postalCode = :postalCode OR v.city = :city) " +
           "AND v.isActive = true")
    List<Venue> searchByLocation(@Param("postalCode") String postalCode, @Param("city") String city);

    /**
     * Find venues within geographic radius (using PostGIS if available)
     * This is a simplified version - for production, use PostGIS functions
     */
    @Query("SELECT v FROM Venue v WHERE " +
           "v.latitude IS NOT NULL AND v.longitude IS NOT NULL " +
           "AND v.isActive = true " +
           "AND ABS(v.latitude - :lat) <= :radius " +
           "AND ABS(v.longitude - :lng) <= :radius")
    List<Venue> findByLocationWithinRadius(
            @Param("lat") Double latitude,
            @Param("lng") Double longitude,
            @Param("radius") Double radiusDegrees);

    /**
     * Count active venues
     */
    long countByIsActiveTrue();

    /**
     * Check if venue exists by name
     */
    boolean existsByName(String name);
}