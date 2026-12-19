package com.umesh.eventbooking.venue.mapper;

import com.umesh.eventbooking.venue.dto.SeatCreateRequest;
import com.umesh.eventbooking.venue.dto.SeatResponse;
import com.umesh.eventbooking.venue.entity.Seat;
import com.umesh.eventbooking.venue.entity.VenueSection;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {
    public Seat toEntity(VenueSection venueSection,SeatCreateRequest request){
        return  Seat.create(
                venueSection,
                request.seatRow().trim(),
                request.seatNumber());
    }
    public SeatResponse toResponse(Seat seat){
        return new SeatResponse(
                seat.getId(),
                seat.getVenueSection().getId(),
                seat.getSeatRow(),
                seat.getSeatNumber()
        );
    }
}
