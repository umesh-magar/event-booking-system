package com.umesh.eventbooking.venue.repository;

import com.umesh.eventbooking.venue.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findBySectionIdOrderBySeatRowAscSeatNumberAsc(Long sectionId);
    boolean existsBySectionIdAndSeatRowIgnoreCaseAndSeatNumber(Long sectionId,String seatRow, Integer seatNumber);
    Optional<Seat> findByIdAndSectionId(Long seatId, Long sectionId);
}
