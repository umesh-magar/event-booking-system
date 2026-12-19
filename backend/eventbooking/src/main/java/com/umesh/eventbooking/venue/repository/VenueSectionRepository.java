package com.umesh.eventbooking.venue.repository;

import com.umesh.eventbooking.venue.entity.VenueSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface VenueSectionRepository extends JpaRepository<VenueSection, Long> {
    List<VenueSection> findByVenueId(Long venueid);
    Optional<VenueSection> findByIdAndVenueId(Long sectionId, Long venueId);
    boolean existsByVenueIdAndNameIgnoreCase(Long venueId, String sectionName);

}
