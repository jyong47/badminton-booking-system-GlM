package com.badminton.booking.repository;

import com.badminton.booking.model.Court;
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
 * Repository interface for Court entity
 */
@Repository
public interface CourtRepository extends JpaRepository<Court, UUID>, JpaSpecificationExecutor<Court> {

    /**
     * Find courts by venue
     */
    List<Court> findByVenue(Venue venue);

    /**
     * Find courts by venue ID
     */
    List<Court> findByVenueId(UUID venueId);

    /**
     * Find active courts by venue
     */
    List<Court> findByVenueAndIsActiveTrue(Venue venue);

    /**
     * Find active courts by venue ID
     */
    List<Court> findByVenueIdAndIsActiveTrue(UUID venueId);

    /**
     * Find court by venue and name
     */
    Optional<Court> findByVenueAndName(Venue venue, String name);

    /**
     * Find court by venue ID and name
     */
    Optional<Court> findByVenueIdAndName(UUID venueId, String name);

    /**
     * Find courts by type
     */
    List<Court> findByCourtTypeAndIsActiveTrue(String courtType);

    /**
     * Find courts by surface type
     */
    List<Court> findBySurfaceTypeAndIsActiveTrue(String surfaceType);

    /**
     * Find all active courts
     */
    List<Court> findByIsActiveTrue();

    /**
     * Find court by ID and active status
     */
    Optional<Court> findByIdAndIsActiveTrue(UUID id);

    /**
     * Find courts with specific amenity (JSONB query)
     */
    @Query("SELECT c FROM Court c WHERE " +
           "c.isActive = true AND " +
           "c.amenities IS NOT NULL AND " +
           "CAST(c.amenities->>:amenityKey AS TEXT) = 'true'")
    List<Court> findByAmenity(@Param("amenityKey") String amenityKey);

    /**
     * Count active courts by venue
     */
    long countByVenueIdAndIsActiveTrue(UUID venueId);

    /**
     * Check if court exists by venue and name
     */
    boolean existsByVenueIdAndName(UUID venueId, String name);

    /**
     * Find courts by venue with pagination
     */
    @Query("SELECT c FROM Court c WHERE " +
           "c.venue.id = :venueId AND c.isActive = true " +
           "ORDER BY c.name")
    List<Court> findActiveCourtsByVenueOrdered(@Param("venueId") UUID venueId);
}