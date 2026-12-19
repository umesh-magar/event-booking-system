package com.umesh.eventbooking.venue.service;

import com.umesh.eventbooking.common.exception.ApiException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.venue.dto.VenueCreateRequest;
import com.umesh.eventbooking.venue.dto.VenueResponse;
import com.umesh.eventbooking.venue.dto.VenueUpdateRequest;
import com.umesh.eventbooking.venue.entity.Venue;
import com.umesh.eventbooking.venue.mapper.VenueMapper;
import com.umesh.eventbooking.venue.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VenueService {
    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;
    @Transactional
    public VenueResponse createVenue(VenueCreateRequest request){
        String name=request.name().trim();
        String city=request.city().trim();
        boolean exists= venueRepository.existsByNameIgnoreCaseAndCityIgnoreCase(name,city);
        if(exists){
            throw new ApiException(HttpStatus.CONFLICT,"A venue with this name already exists in the city");
        }
        Venue venue=venueMapper.toEntity(request);
        Venue savedVenue=venueRepository.save(venue);
        return venueMapper.toResponse(savedVenue);
    }
    @Transactional(readOnly = true)
    public List<VenueResponse> getAllVenues(){
        return venueRepository.findAll()
                .stream()
                .map(venueMapper::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public VenueResponse getVenueById(Long venueId){
        Venue venue=venueRepository.findById(venueId).orElseThrow(()->
                new ResourceNotFoundException("venue not found"));
        return venueMapper.toResponse(venue);
    }
    @Transactional
    public VenueResponse updateVenue(Long venueId, VenueUpdateRequest request){
        Venue venue=venueRepository.findById(venueId).orElseThrow(()->
                new ResourceNotFoundException("Venue not found"));
        String name=request.name().trim();
        String city=request.city().trim();
        boolean duplicate =venueRepository.existsByNameIgnoreCaseAndCityIgnoreCase(name,city);
        if(duplicate && !venue.getName().equalsIgnoreCase(name) && !venue.getCity().equalsIgnoreCase(city)){
            throw new ApiException(HttpStatus.CONFLICT,"A venue with this name already exists in the city");
        }
        venue.updateDetails(request);
        return venueMapper.toResponse(venue);
    }
    @Transactional
    public void deleteVenue(Long venueId){
        Venue venue=venueRepository.findById(venueId).orElseThrow(()->
                new ResourceNotFoundException("Venue not found"));
        venueRepository.delete(venue);
    }
}
