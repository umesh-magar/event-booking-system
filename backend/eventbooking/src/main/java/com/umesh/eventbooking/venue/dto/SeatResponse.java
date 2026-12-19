package com.umesh.eventbooking.venue.dto;

public record SeatResponse(
        Long seatId,
        Long sectionId,
        String seatRow,
        Integer seatNumber
){
}
