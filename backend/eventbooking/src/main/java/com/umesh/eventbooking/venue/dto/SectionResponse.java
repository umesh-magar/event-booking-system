package com.umesh.eventbooking.venue.dto;

import com.umesh.eventbooking.venue.entity.SectionType;

public record SectionResponse(
        Long sectionId,
        Long venueId,
        String sectionName,
        SectionType sectionType
) {
}
