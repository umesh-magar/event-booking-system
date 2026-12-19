package com.umesh.eventbooking.event.repository;

import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizerId(Long organizerId);
    List<Event> findByCategoryId(Long categoryId);
    List<Event> findByStatus(EventStatus status);
    Optional<Event> findByIdAndOrganizerId(Long eventId,Long organizerId);
    boolean existsByTitleAndOrganizerId(String eventTitle,Long organizerId);
    List<Event> findByStatusOrderByCreatedAtDesc(EventStatus status);
    Optional<Event> findByIdAndStatus(Long id,EventStatus status);
    List<Event> findByCategoryIdAndStatus(Long categoryId,EventStatus status);
    List<Event> findByTitleContainingIgnoreCaseAndStatus(String title, EventStatus status);
}
