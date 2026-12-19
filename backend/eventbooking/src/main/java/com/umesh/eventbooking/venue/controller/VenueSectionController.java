package com.umesh.eventbooking.venue.controller;

import com.umesh.eventbooking.venue.dto.SectionCreateRequest;
import com.umesh.eventbooking.venue.dto.SectionResponse;
import com.umesh.eventbooking.venue.dto.SectionUpdateRequest;
import com.umesh.eventbooking.venue.service.VenueSectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/admin/venues/{venueId}/sections")
@RequiredArgsConstructor
public class VenueSectionController {
    private final VenueSectionService venueSectionService;
    @PostMapping
    public ResponseEntity<SectionResponse> createSection(@PathVariable Long venueId, @Valid @RequestBody SectionCreateRequest request){
        SectionResponse response=venueSectionService.createSection(venueId,request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<SectionResponse>> getSectionByVenue(@PathVariable Long venueId){
        List<SectionResponse> responses=venueSectionService.getSectionByVenue(venueId);
        return ResponseEntity.ok(responses);
    }
    @GetMapping("/{sectionId}")
    public ResponseEntity<SectionResponse> getSectionById(@PathVariable Long venueId, @PathVariable Long sectionId){
        SectionResponse response=venueSectionService.getSectionById(venueId,sectionId);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/{sectionId}")
    public ResponseEntity<SectionResponse> updateSection(@PathVariable Long venueId, @PathVariable Long sectionId, @Valid @RequestBody SectionUpdateRequest request){
        SectionResponse response=venueSectionService.updateSection(venueId,sectionId,request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{sectionId}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long venueId, Long sectionId){
        venueSectionService.deleteSection(venueId,sectionId);
        return ResponseEntity.noContent().build();
    }

}
