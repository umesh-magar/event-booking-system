package com.umesh.eventbooking.event.mapper;

import com.umesh.eventbooking.event.dto.CategoryCreateRequest;
import com.umesh.eventbooking.event.dto.CategoryResponse;
import com.umesh.eventbooking.event.entity.EventCategory;
import org.springframework.stereotype.Component;

@Component
public class EventCategoryMapper {
    public CategoryResponse toResponse(EventCategory category){
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescriptions(),
                category.getCreatedAt()
        );
    }
}
