package com.umesh.eventbooking.ticket.controller;

import com.umesh.eventbooking.ticket.dto.TicketTypeResponse;
import com.umesh.eventbooking.ticket.service.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events/{eventId}/sessions/{sessionId}/ticket-type")
@RequiredArgsConstructor
public class PublicTicketTypeController {
    private final TicketTypeService ticketTypeService;
    public ResponseEntity<List<TicketTypeResponse>> getAllPublicTicket(@PathVariable Long eventId, @PathVariable Long sessionId){
        List<TicketTypeResponse> responses=ticketTypeService.getPublicTicketTypes(eventId,sessionId);
        return  ResponseEntity.ok(responses);
    }

}
