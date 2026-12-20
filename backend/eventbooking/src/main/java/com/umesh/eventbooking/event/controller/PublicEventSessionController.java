package com.umesh.eventbooking.event.controller;

import com.umesh.eventbooking.event.dto.SessionResponse;
import com.umesh.eventbooking.event.service.EventSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events/{eventId}/sessions")
@RequiredArgsConstructor
public class PublicEventSessionController {
    private  final EventSessionService eventSessionService;
    
    @GetMapping
    public ResponseEntity<List<SessionResponse>> getPublicSessions(@PathVariable Long eventId){
        List<SessionResponse> responses= eventSessionService.getPublicSessionByEvent(eventId);
        return  ResponseEntity.ok(responses);
    }
}
