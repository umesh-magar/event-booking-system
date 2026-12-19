package com.umesh.eventbooking.venue.service;

import com.umesh.eventbooking.common.exception.ApiException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.venue.dto.SectionCreateRequest;
import com.umesh.eventbooking.venue.dto.SectionResponse;
import com.umesh.eventbooking.venue.dto.SectionUpdateRequest;
import com.umesh.eventbooking.venue.entity.Venue;
import com.umesh.eventbooking.venue.entity.VenueSection;
import com.umesh.eventbooking.venue.mapper.VenueSectionMapper;
import com.umesh.eventbooking.venue.repository.VenueRepository;
import com.umesh.eventbooking.venue.repository.VenueSectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VenueSectionService {
    private  final VenueRepository venueRepository;
    private final VenueSectionRepository venueSectionRepository;
    private final VenueSectionMapper venueSectionMapper;
    @Transactional
    public SectionResponse createSection(Long venueId,SectionCreateRequest request){
        Venue venue=venueRepository.findById(venueId).orElseThrow(()->
            new ResourceNotFoundException("Venue not found with this Id " + venueId)
        );
        boolean exists=venueSectionRepository.existsByVenueIdAndNameIgnoreCase(venueId,request.name().trim());
        if(exists){
            throw  new ApiException(HttpStatus.CONFLICT,"Section already exists in this venue");
        }
        VenueSection section=venueSectionMapper.toEntity(venue,request);
        VenueSection savedSection=venueSectionRepository.save(section);
        return venueSectionMapper.toResponse(savedSection);
    }
    @Transactional(readOnly = true)
    public List<SectionResponse> getSectionByVenue(Long venueId){
        Venue venue=venueRepository.findById(venueId).orElseThrow(()->
                new ResourceNotFoundException("Venue not found with this id " + venueId));
        return venueSectionRepository.findByVenueId(venueId)
                .stream()
                .map(venueSectionMapper::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public SectionResponse getSectionById(Long venueId, Long sectionId){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        return venueSectionMapper.toResponse(section);
    }
    @Transactional
     public SectionResponse updateSection(Long venueId, Long sectionId, SectionUpdateRequest request){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId, venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        boolean duplicate=venueSectionRepository.existsByVenueIdAndNameIgnoreCase(venueId,request.name().trim());
        if(duplicate && !section.getName().equalsIgnoreCase(request.name().trim())){
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Section already exists in this venue"
            );
        }
        section.updateDetails(request);
        return venueSectionMapper.toResponse(section);
     }
     @Transactional
     public void deleteSection(Long venueId,Long sectionId){
        VenueSection section= venueSectionRepository.findByIdAndVenueId(sectionId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        venueSectionRepository.delete(section);
     }
}
