package com.umesh.eventbooking.ticket.mapper;

import com.umesh.eventbooking.ticket.dto.TicketTypeResponse;
import com.umesh.eventbooking.ticket.entity.BookingMode;
import com.umesh.eventbooking.ticket.entity.TicketType;
import org.springframework.stereotype.Component;

@Component
public class TicketTypeMapper {
    public TicketTypeResponse toResponse(TicketType ticketType){
        Integer availableQuantity=null;
        if(ticketType.getBookingMode()== BookingMode.GENERAL){
            availableQuantity=
                    ticketType.getCapacity()-ticketType.getHeldQuantity()-ticketType.getSoldQuantity();
        }
        return  new TicketTypeResponse(
                ticketType.getId(),
                ticketType.getSession().getId(),
                ticketType.getName(),
                ticketType.getBookingMode(),
                ticketType.getPrice(),
                ticketType.getCapacity(),
                availableQuantity,
                ticketType.getSalesStart(),
                ticketType.getSalesEnd(),
                ticketType.isActive()
        );
    }
}
