package com.umesh.eventbooking.venue.service;

import com.umesh.eventbooking.common.exception.ApiException;
import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.venue.dto.SeatCreateRequest;
import com.umesh.eventbooking.venue.dto.SeatResponse;
import com.umesh.eventbooking.venue.dto.SeatUpdateRequest;
import com.umesh.eventbooking.venue.entity.Seat;
import com.umesh.eventbooking.venue.entity.SectionType;
import com.umesh.eventbooking.venue.entity.VenueSection;
import com.umesh.eventbooking.venue.mapper.SeatMapper;
import com.umesh.eventbooking.venue.repository.SeatRepository;
import com.umesh.eventbooking.venue.repository.VenueSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SeatService {
    private final SeatRepository seatRepository;
    private final VenueSectionRepository venueSectionRepository;
    private final SeatMapper seatMapper;
    @Transactional
    public SeatResponse createSeat(Long venueId, Long sectionId, SeatCreateRequest request){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId,venueId).orElseThrow(()->
                new ResourceNotFoundException("section not found in this venue"));
        if(section.getSectionType()!= SectionType.SEATED){
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Seat can only be created inside SEATED section "
            );
        }
        String seatRow= request.seatRow().trim().toUpperCase(Locale.ROOT);
        boolean exists=seatRepository.existsBySectionIdAndSeatRowIgnoreCaseAndSeatNumber(
                sectionId,
                seatRow,
                request.seatNumber()
        );
        if(exists){
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "This seat already exist in this section"
            );
        }
        Seat seat=seatMapper.toEntity(section, request);
        Seat savedSeat=seatRepository.save(seat);
        return seatMapper.toResponse(savedSeat);
    }
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatBySection(Long venueId, Long sectionId){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId, venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        if(section.getSectionType()!=SectionType.SEATED){
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "This section does not have individual seats");
        }
        return seatRepository.findBySectionIdOrderBySeatRowAscSeatNumberAsc(sectionId)
                .stream()
                .map(seatMapper::toResponse)
                .toList();

    }
    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long venueId, Long sectionId, Long seatId){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        Seat seat= seatRepository.findByIdAndSectionId(seatId,sectionId).orElseThrow(()->
                new ResourceNotFoundException("Seat not found in this section"));
        return seatMapper.toResponse(seat);
    }
    @Transactional
   public SeatResponse updateSeat(Long venueId,Long sectionId, Long seatId, SeatUpdateRequest request){
        VenueSection section=venueSectionRepository.findByIdAndVenueId(sectionId, venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
        Seat seat=seatRepository.findByIdAndSectionId(seatId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Seat not found in this section"));
        String seatRow=request.seatRow().trim().toUpperCase(Locale.ROOT);
       boolean duplicate=seatRepository.existsBySectionIdAndSeatRowIgnoreCaseAndSeatNumber(
               sectionId,
               seatRow,
               request.seatNumber()
       );
       if(duplicate && !seat.getSeatRow().equalsIgnoreCase(seatRow) && !seat.getSeatNumber().equals(request.seatNumber())){
           throw new ApiException(
                   HttpStatus.CONFLICT,
                   "This seat already exists in this section"
           );
       }
       seat.updateDetails(request);
       return seatMapper.toResponse(seat);
   }
   @Transactional
   public void deleteSeat(Long venueId, Long sectionId, Long seatId){
        venueSectionRepository.findByIdAndVenueId(sectionId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Section not found in this venue"));
       Seat seat= seatRepository.findByIdAndSectionId(seatId,venueId).orElseThrow(()->
                new ResourceNotFoundException("Seat not found in this Section"));
        seatRepository.delete(seat);
   }
}
