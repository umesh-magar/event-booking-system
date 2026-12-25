package com.umesh.eventbooking.booking.service;

import com.umesh.eventbooking.booking.entity.Booking;
import com.umesh.eventbooking.booking.entity.BookingItem;
import com.umesh.eventbooking.booking.entity.BookingStatus;
import com.umesh.eventbooking.booking.repository.BookingRepository;
import com.umesh.eventbooking.ticket.entity.BookingMode;
import com.umesh.eventbooking.ticket.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingExpirationService {
    private final BookingRepository bookingRepository;
    private final TicketTypeRepository ticketTypeRepository;
    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void expiredPendingBooking(){
        Instant now =Instant.now();
        List<Booking> expiredBookings=bookingRepository.findExpiredBookingsForUpdate(BookingStatus.PENDING_PAYMENT,now);
        for(Booking booking:expiredBookings){
            for(BookingItem item: booking.getItems()){
                int updateRows=ticketTypeRepository.releaseGeneralAdmission(
                        item.getTicketType().getId(),
                        item.getQuantity(),
                        BookingMode.GENERAL
                );
                if(updateRows==0){
                    throw  new IllegalStateException("Failed to release ticket inventory for booking");
                }
            }
            booking.expire();
        }
    }
}
