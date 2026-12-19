package com.umesh.eventbooking.event.controller;

import com.umesh.eventbooking.event.dto.EventResponse;
import com.umesh.eventbooking.event.service.EventService;
import jakarta.validation.constraints.Negative;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/events")
public class PublicEventController {
    private  final EventService eventService;
    public PublicEventController(EventService eventService){
        this.eventService=eventService;
    }
    @GetMapping
    public ResponseEntity<List<EventResponse>> getPublishedEvents(){
        return ResponseEntity.ok(eventService.getPublishEvents());
    }
    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long eventId){
        return ResponseEntity.ok(eventService.getEventById(eventId));
    }
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<EventResponse>> getEventsByCategory(@PathVariable Long categoryId){
        return ResponseEntity.ok(eventService.getPublishedEventsByCategory(categoryId));
    }
    @GetMapping("/search")
    public ResponseEntity<List<EventResponse>> searchPublishEvents(@RequestParam String keyword){
        return ResponseEntity.ok(eventService.searchPublishedEvents(keyword));
    }
}
