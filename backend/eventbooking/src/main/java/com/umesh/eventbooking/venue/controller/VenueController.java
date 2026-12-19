package com.umesh.eventbooking.venue.controller;

import com.umesh.eventbooking.venue.dto.VenueCreateRequest;
import com.umesh.eventbooking.venue.dto.VenueResponse;
import com.umesh.eventbooking.venue.dto.VenueUpdateRequest;
import com.umesh.eventbooking.venue.service.VenueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/venues")
@RequiredArgsConstructor
public class VenueController {
    private final VenueService venueService;

    @PostMapping
    public ResponseEntity<VenueResponse> createVenue(@Valid @RequestBody VenueCreateRequest request) {
        VenueResponse response = venueService.createVenue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<VenueResponse>> getALlVenue() {
        return ResponseEntity.ok(venueService.getAllVenues());
    }

    @GetMapping("/{venueId}")
    public ResponseEntity<VenueResponse> getVenueById(@PathVariable Long venueId) {
        VenueResponse response = venueService.getVenueById(venueId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{venueId}")
    public ResponseEntity<VenueResponse> updateVenue(@PathVariable Long venueId, @Valid @RequestBody VenueUpdateRequest request) {
        VenueResponse response = venueService.updateVenue(venueId,request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{venueId}")
    public ResponseEntity<Void> deleteVenue(@PathVariable Long venueId){
        venueService.deleteVenue(venueId);
        return ResponseEntity.noContent().build();
    }

}
