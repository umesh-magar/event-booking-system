package com.umesh.eventbooking.booking.repository;

import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByBookingReference(String bookingReference);

    Optional<Booking> findByIdAndUserId(Long bookingId, Long userId);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findBySessionId(Long sessionId);

    List<Booking> findByStatusAndExpiresAtLessThanEqual(BookingStatus status, Instant now);
}