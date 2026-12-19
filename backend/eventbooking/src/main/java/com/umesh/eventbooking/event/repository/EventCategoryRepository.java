package com.umesh.eventbooking.event.repository;

import com.umesh.eventbooking.event.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface EventCategoryRepository extends JpaRepository<EventCategory,Long> {
    Optional<EventCategory> findByName(String name);
    boolean existsByName(String name);
    boolean existsByNameAndIgnoreCase(String name);
}
