package com.umesh.eventbooking.venue.mapper;

import com.umesh.eventbooking.venue.dto.SectionCreateRequest;
import com.umesh.eventbooking.venue.dto.SectionResponse;
import com.umesh.eventbooking.venue.entity.Venue;
import com.umesh.eventbooking.venue.entity.VenueSection;
import org.springframework.stereotype.Component;

@Component
public class VenueSectionMapper {
    public VenueSection toEntity(Venue venue, SectionCreateRequest request){
        return VenueSection.create(
                venue,
                request.name().trim(),
                request.sectionType());
    }
    public SectionResponse toResponse(VenueSection section){
        return  new SectionResponse(
                section.getId(),
                section.getVenue().getId(),
                section.getName(),
                section.getSectionType()
        );
    }
}
