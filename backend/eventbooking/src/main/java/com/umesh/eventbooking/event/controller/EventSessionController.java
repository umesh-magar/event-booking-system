package com.umesh.eventbooking.event.controller;

import com.umesh.eventbooking.event.dto.SessionCreateRequest;
import com.umesh.eventbooking.event.dto.SessionResponse;
import com.umesh.eventbooking.event.dto.SessionUpdateRequest;
import com.umesh.eventbooking.event.service.EventSessionService;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organizers/events/{eventId}/sessions")
@RequiredArgsConstructor
public class EventSessionController {
    private  final EventSessionService eventSessionService;
    @PostMapping
    public ResponseEntity<SessionResponse> response(@PathVariable Long eventId, @Valid @RequestBody SessionCreateRequest request, @AuthenticationPrincipal UserPrincipal userPrincipal){
        SessionResponse response=eventSessionService.createSession(eventId,userPrincipal.getUser().getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<SessionResponse>> getSessionByEvent(@PathVariable long eventId, @AuthenticationPrincipal UserPrincipal principal){
        List<SessionResponse> responses=eventSessionService.getSessionByEvent(eventId,principal.getUser().getUserId());
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> getSessionById(@PathVariable Long eventId,@PathVariable Long sessionId, @AuthenticationPrincipal UserPrincipal userPrincipal){
        SessionResponse response=eventSessionService.getSessionById(eventId,userPrincipal.getUser().getUserId(), sessionId);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> updateSession(@PathVariable Long eventId, @PathVariable Long sessionId, @Valid @RequestBody SessionUpdateRequest request, @AuthenticationPrincipal UserPrincipal userPrincipal){
        SessionResponse response=eventSessionService.updateSession(eventId,userPrincipal.getUser().getUserId(),sessionId,request);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/{sessionId}/cancel")
    public ResponseEntity<SessionResponse> cancelSession(@PathVariable Long eventId, @PathVariable Long sessionId, @AuthenticationPrincipal UserPrincipal principal){
        SessionResponse response=eventSessionService.cancelSession(eventId,principal.getUser().getUserId(), sessionId);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/{sessionId}/complete")
    public ResponseEntity<SessionResponse> completeSession(@PathVariable Long eventId, @PathVariable Long sessionId, @AuthenticationPrincipal  UserPrincipal principal){
        SessionResponse response=eventSessionService.completeSession(eventId,principal.getUser().getUserId(),sessionId);
        return ResponseEntity.ok(response);
    }

}
