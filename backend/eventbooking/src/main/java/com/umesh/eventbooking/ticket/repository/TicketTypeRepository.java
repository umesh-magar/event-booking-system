package com.umesh.eventbooking.ticket.repository;

import com.umesh.eventbooking.ticket.entity.BookingMode;
import com.umesh.eventbooking.ticket.entity.TicketType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TicketTypeRepository extends JpaRepository<TicketType,Long> {
    List<TicketType> findBySessionId(Long sessionId);
    List<TicketType> findBySessionIdAndActiveTrue(Long sessionId);
    Optional<TicketType> findByIdAndSessionId(Long id, Long sessionId);
    boolean existsBySessionIdAndNameIgnoreCase(Long sessionId,String name);
    @Modifying
    @Query("""
            UPDATE TicketType t
            SET t.heldQuantity = t.heldQuantity +  :quantity
            WHERE t.id = :ticketTypeId
            AND t.bookingMode = :bookingMode
            AND t.active = true
            AND t.heldQuantity + t.soldQuantity + :quantity <= t.capacity
            """)
    int reserveGeneralAdmission(
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("quantity") int quantity,
            @Param("bookingMode") BookingMode bookingMode
    );
    @Modifying
    @Query("""
            UPDATE ticketType t
            SET t.heldQuantity = t.heldQuantity - :quantity
            WHERE t.id = :ticketTypeId
            AND t.bookingMode = :bookingMode
            AND t.heldQuantity => :quantity
            """)
    int releaseGeneralAdmission(
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("quantity") int quantity,
            @Param("bookingMode") BookingMode bookingMode
    );

    @Modifying
    @Query("""
              UPDATE ticketType t
              SET t.heldQuantity = t.heldQuantity - :quantity,
              t.soldQuantity = t.soldQuantity + :quantity
              WHERE t.ticketTypeId = :ticketTypeId
              AND t.bookingMode = :bookingMode
              AND t.heldQuantity => :quantity
            """
    )
    int confirmGeneralAdmission(
            @Param("ticketTypeId") Long ticketTypeId,
            @Param("quantity") int quantity,
            @Param("bookingMode") BookingMode bookingMode
    );

}
