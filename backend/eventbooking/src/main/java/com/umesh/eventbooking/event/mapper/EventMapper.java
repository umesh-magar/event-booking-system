package com.umesh.eventbooking.event.mapper;

import com.umesh.eventbooking.event.dto.EventCreateRequest;
import com.umesh.eventbooking.event.dto.EventResponse;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventCategory;
import com.umesh.eventbooking.users.entity.User;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {
   public Event toEntity(EventCreateRequest request, User organizer, EventCategory category){
       return Event.createDraft(
               organizer,
               category,
               request.title().trim(),
               request.descriptions(),
               request.bannerUrl());
   };
   public EventResponse toResponse(Event event){
       return new EventResponse(
               event.getId(),
               event.getTitle(),
               event.getDescriptions(),
               event.getBanner_url(),
               event.getStatus(),
               event.getOrganizer().getUserId(),
               event.getCategory().getId(),
               event.getCategory().getName(),
               event.getCreatedAt(),
               event.getUpdatedAt()
       );
   }
}
