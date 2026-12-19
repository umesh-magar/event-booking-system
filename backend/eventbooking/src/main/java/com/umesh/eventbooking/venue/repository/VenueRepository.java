package com.umesh.eventbooking.venue.repository;

import com.umesh.eventbooking.venue.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    List<Venue> findByCityIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndCityIgnoreCase(String name, String city);

}
