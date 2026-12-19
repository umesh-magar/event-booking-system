package com.umesh.eventbooking.venue.mapper;

import com.umesh.eventbooking.venue.dto.VenueCreateRequest;
import com.umesh.eventbooking.venue.dto.VenueResponse;
import com.umesh.eventbooking.venue.entity.Venue;
import org.springframework.stereotype.Component;

@Component
public class VenueMapper {
    public Venue toEntity(VenueCreateRequest request){
        return Venue.create(
                request.name().trim(),
                request.address().trim(),
                request.city().trim(),
                request.capacity());
    }
    public VenueResponse toResponse(Venue venue){
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getAddress(),
                venue.getCity(),
                venue.getCapacity(),
                venue.getCreatedAt()
        );
    }
}
