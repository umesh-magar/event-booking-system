package com.umesh.eventbooking.event.controller;

import com.umesh.eventbooking.event.dto.EventCreateRequest;
import com.umesh.eventbooking.event.dto.EventResponse;
import com.umesh.eventbooking.event.dto.EventUpdateRequest;
import com.umesh.eventbooking.event.service.EventService;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/organizer/events")
public class EventController {
    private final EventService eventService;
    public EventController(EventService eventService){
        this.eventService=eventService;
    }
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventCreateRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal
            ){
        EventResponse eventResponse=eventService.createEvent(request,
                userPrincipal.getUser().getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(eventResponse);
    };
    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal){
        EventResponse response=eventService.getEventById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    @GetMapping
   public ResponseEntity<List<EventResponse>> getMyEvents(@AuthenticationPrincipal UserPrincipal userPrincipal){
       List<EventResponse> responses=eventService.getEventsByOrganizer(userPrincipal.getUser().getUserId());
       return ResponseEntity.status(HttpStatus.OK).body(responses);
   };
    @PutMapping("/{id}")
   public ResponseEntity<EventResponse> updateEvent(@PathVariable Long id, @Valid @RequestBody  EventUpdateRequest request,@AuthenticationPrincipal UserPrincipal principal){
       EventResponse response=eventService.updateEvent(id,principal.getUser().getUserId(),request);
       return ResponseEntity.status(HttpStatus.OK).body(response);
   }
   @PatchMapping("/{id}/cancel")
   public ResponseEntity<EventResponse> cancelEvent(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal){
        EventResponse response=eventService.cancelEvent(id,principal.getUser().getUserId());
        return ResponseEntity.ok(response);
   }
   @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publishEvent(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal){
        EventResponse response=eventService.publishEvent(id,principal.getUser().getUserId());
        return  ResponseEntity.ok(response);
   }

}
