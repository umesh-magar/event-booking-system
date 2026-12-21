package com.umesh.eventbooking.ticket.repository;

import com.umesh.eventbooking.ticket.entity.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TicketTypeRepository extends JpaRepository<TicketType,Long> {
    List<TicketType> findBySessionId(Long sessionId);
    List<TicketType> findBySessionIdAndActiveTrue(Long sessionId);
    Optional<TicketType> findByIdAndSessionId(Long id, Long sessionId);
    boolean existsBySessionIdAndNameIgnoreCase(Long sessionId,String name);
}
