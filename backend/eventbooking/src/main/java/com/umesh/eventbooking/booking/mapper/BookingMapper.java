package com.umesh.eventbooking.booking.mapper;

import com.umesh.eventbooking.booking.dto.BookingItemResponse;
import com.umesh.eventbooking.booking.dto.BookingResponse;
import com.umesh.eventbooking.booking.entity.Booking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
@RequiredArgsConstructor
public class BookingMapper {
  private final BookingItemMapper bookingItemMapper;
    public BookingResponse toResponse(Booking booking){
        List<BookingItemResponse> items=booking.getItems().stream().map(bookingItemMapper::toResponse).toList();
        return  new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getSession().getId(),
                booking.getSession().getEvent().getTitle(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getExpiresAt(),
                items,
                booking.getCreatedAt()
        );
    }
}
