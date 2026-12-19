package com.umesh.eventbooking.venue.controller;

import com.umesh.eventbooking.venue.dto.SeatCreateRequest;
import com.umesh.eventbooking.venue.dto.SeatResponse;
import com.umesh.eventbooking.venue.dto.SeatUpdateRequest;
import com.umesh.eventbooking.venue.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/venues/{venueId}/sections/{sectionId}/seats")
@RequiredArgsConstructor
public class SectionController {
    private  final SeatService seatService;
    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(@PathVariable Long venueId, @PathVariable Long sectionId, @Valid @RequestBody SeatCreateRequest request){
        SeatResponse response=seatService.createSeat(venueId,sectionId,request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<SeatResponse>> getSeatsBySection(@PathVariable Long venueId, @PathVariable Long sectionId){
        List<SeatResponse> responses=seatService.getSeatBySection(venueId,sectionId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/{seatId}")
    public ResponseEntity<SeatResponse> getSeatById(@PathVariable Long venueId, @PathVariable Long sectionId, @PathVariable Long seatId){
        SeatResponse response=seatService.getSeatById(venueId,sectionId,seatId);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{seatId}")
    public ResponseEntity<SeatResponse> updateSeat(@PathVariable Long venueId, @PathVariable Long sectionId, @PathVariable Long seatId, @Valid @RequestBody SeatUpdateRequest request){
        SeatResponse response=seatService.updateSeat(venueId, sectionId, seatId, request);
        return  ResponseEntity.ok(response);
    }
    @DeleteMapping("/{seatId}")
    public ResponseEntity<Void> deleteSeat(@PathVariable Long venueId, @PathVariable Long sectionId, @PathVariable Long seatId){
        seatService.deleteSeat(venueId,sectionId,seatId);
        return ResponseEntity.noContent().build();
    }
}
