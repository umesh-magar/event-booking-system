package com.umesh.eventbooking.booking.mapper;

import com.umesh.eventbooking.booking.dto.BookingItemResponse;
import com.umesh.eventbooking.booking.entity.BookingItem;
import org.springframework.stereotype.Component;

@Component
public class BookingItemMapper {
    public BookingItemResponse toResponse(BookingItem item){
        return new BookingItemResponse(
                item.getBookingId(),
                item.getTicketType().getId(),
                item.getTicketType().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubTotal()
        );
    }
}
