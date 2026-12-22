package com.umesh.eventbooking.ticket.controller;

import com.umesh.eventbooking.ticket.dto.GeneralTicketTypeCreateRequest;
import com.umesh.eventbooking.ticket.dto.ReservedTicketTypeCreateRequest;
import com.umesh.eventbooking.ticket.dto.TicketTypeResponse;
import com.umesh.eventbooking.ticket.dto.TicketTypeUpdateRequest;
import com.umesh.eventbooking.ticket.service.TicketTypeService;
import com.umesh.eventbooking.users.entity.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organizer/events/{eventId}/sessions/{sessionsId}/ticket-types")
@RequiredArgsConstructor
public class TicketTypeController {
    private final TicketTypeService ticketTypeService;
    @PostMapping("/General")
    public ResponseEntity<TicketTypeResponse> createGeneralTicketType(@PathVariable Long eventId, @PathVariable Long sessionId, @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody GeneralTicketTypeCreateRequest request){
        TicketTypeResponse response=ticketTypeService.createGeneralTicketType(eventId,sessionId,principal.getUser().getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/reserved")
    public ResponseEntity<TicketTypeResponse> createReservedTicketType(@PathVariable Long eventId, @PathVariable Long sessionId, @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody ReservedTicketTypeCreateRequest request){
        TicketTypeResponse response=ticketTypeService.createReservedTicketType(eventId,sessionId,principal.getUser().getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<TicketTypeResponse>> getTicketTypes(@PathVariable Long eventId, @PathVariable Long sessionId,@AuthenticationPrincipal UserPrincipal principal){
        List<TicketTypeResponse> responses=ticketTypeService.findBySession(eventId,sessionId,principal.getUser().getUserId());
        return ResponseEntity.ok(responses);
    }
    @GetMapping
    public ResponseEntity<List<TicketTypeResponse>> getTicketTypes(@PathVariable Long eventId, @PathVariable Long sessionId){
        List<TicketTypeResponse> responses=ticketTypeService.getPublicTicketTypes(eventId,sessionId);
        return ResponseEntity.ok(responses);
    }
    @PutMapping("/{ticketTypeId")
    public ResponseEntity<TicketTypeResponse> updateTicketType(@PathVariable Long eventId, @PathVariable Long sessionId, @PathVariable Long ticketTypeId, @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody TicketTypeUpdateRequest request){
        TicketTypeResponse response=ticketTypeService.updateTicketType(eventId,sessionId,ticketTypeId,principal.getUser().getUserId(),request);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/{ticketTypeId}/deactivate")
    public ResponseEntity<TicketTypeResponse> deactivateTicketType(@PathVariable Long eventId, @PathVariable Long sessionId,@PathVariable Long ticketTypeId, @AuthenticationPrincipal UserPrincipal principal){
        TicketTypeResponse response=ticketTypeService.deactivateTicketType(eventId,sessionId,ticketTypeId,principal.getUser().getUserId());
        return ResponseEntity.ok(response);
    }
    @PostMapping("/{ticketTypeId}/activate")
    public ResponseEntity<TicketTypeResponse> activateTicketType(@PathVariable Long eventId, @PathVariable Long sessionId, @PathVariable Long ticketTypeId, @AuthenticationPrincipal UserPrincipal principal){
        TicketTypeResponse response=ticketTypeService.activateTicketType(eventId,sessionId,ticketTypeId,principal.getUser().getUserId());
        return ResponseEntity.ok(response);
    }
}
