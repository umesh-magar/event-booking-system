package com.umesh.eventbooking.booking.repository;

import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM Booking b WHERE b.id = :bookingId
            """)
    Optional<Booking> findByIdForUpdate(@Param("bookingId") Long bookingId);

    Optional<Booking> findByIdAndUserId(Long bookingId, Long userId);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findBySessionId(Long sessionId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b
            FROM Booking b
            WHERE b.status = :bookingStatus
            AND b.expiresAt <= :now
           """)
    List<Booking> findExpiredBookingsForUpdate(@Param("status") BookingStatus status,@Param("now") Instant now);
}