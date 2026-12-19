package com.umesh.eventbooking.event.service;

import com.umesh.eventbooking.common.exception.ResourceNotFoundException;
import com.umesh.eventbooking.event.dto.EventCreateRequest;
import com.umesh.eventbooking.event.dto.EventResponse;
import com.umesh.eventbooking.event.dto.EventUpdateRequest;
import com.umesh.eventbooking.event.entity.Event;
import com.umesh.eventbooking.event.entity.EventCategory;
import com.umesh.eventbooking.event.entity.EventStatus;
import com.umesh.eventbooking.event.mapper.EventMapper;
import com.umesh.eventbooking.event.repository.EventCategoryRepository;
import com.umesh.eventbooking.event.repository.EventRepository;
import com.umesh.eventbooking.users.entity.User;
import com.umesh.eventbooking.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final UserRepository userRepository;
    private final EventCategoryRepository eventCategoryRepository;
    public EventService(EventRepository eventRepository, EventMapper eventMapper, UserRepository userRepository, EventCategoryRepository eventCategoryRepository){
        this.eventRepository=eventRepository;
        this.eventMapper=eventMapper;
        this.userRepository=userRepository;
        this.eventCategoryRepository=eventCategoryRepository;
    }
    @Transactional
    public EventResponse createEvent(EventCreateRequest request, Long organizerId){
        User organizer=userRepository.findById(organizerId).orElseThrow(()->
                new ResourceNotFoundException("Organizer not found"));
        EventCategory category= (EventCategory) eventCategoryRepository.findById(request.categoryId()).orElseThrow(()->
                new ResourceNotFoundException(" Event Category not found"));
        Event event=eventMapper.toEntity(request,organizer,category);
        Event savedEvent=eventRepository.save(event);
        return eventMapper.toResponse(savedEvent);
    }
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId){
        Event event=eventRepository.findById(eventId).orElseThrow(()->
                new ResourceNotFoundException("Event not found with this id " + eventId));
        return eventMapper.toResponse(event);
    }
    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByOrganizer(Long organizerId){
        List<Event> events=eventRepository.findByOrganizerId(organizerId);
        return events.stream().map(eventMapper::toResponse).toList();
    }
    @Transactional
    public EventResponse updateEvent(Long eventId, Long organizerId, EventUpdateRequest request){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found"));
        EventCategory category= (EventCategory) eventCategoryRepository.findById(request.categoryId()).orElseThrow(()->
                new ResourceNotFoundException("Event category not found"));
        event.updateDetails(request,category);
        return eventMapper.toResponse(event);
    }
    @Transactional
    public EventResponse publishEvent(Long eventId, Long organizerId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found"));
        event.publish();
        return eventMapper.toResponse(event);
    }
    @Transactional
    public EventResponse cancelEvent(Long eventId, Long organizerId){
        Event event=eventRepository.findByIdAndOrganizerId(eventId,organizerId).orElseThrow(()->
                new ResourceNotFoundException("Event not found"));
        event.cancel();;
        return eventMapper.toResponse(event);
    }
    @Transactional(readOnly = true)
    public  List<EventResponse> getPublishEvents(){
        return eventRepository.findByStatusOrderByCreatedAtDesc(EventStatus.PUBLISHED)
                .stream().
                map(eventMapper::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public EventResponse getPublishEventById(Long eventId){
        Event event=eventRepository.findByIdAndStatus(eventId,EventStatus.PUBLISHED).orElseThrow(()->
                new ResourceNotFoundException("Event not found"));
        return eventMapper.toResponse(event);
    }
    @Transactional(readOnly = true)
    public List<EventResponse>getPublishedEventsByCategory(Long categoryId){
        List<EventResponse> responses=eventRepository.findByCategoryIdAndStatus(categoryId,EventStatus.PUBLISHED)
                .stream()
                .map(eventMapper::toResponse)
                .toList();
        return responses;

    }
    @Transactional(readOnly = true)
    public List<EventResponse> searchPublishedEvents(String keyword){
        if(keyword==null || keyword.isBlank()){
            return getPublishEvents();
        }
        return eventRepository.findByTitleContainingIgnoreCaseAndStatus(keyword.trim(),EventStatus.PUBLISHED)
                .stream()
                .map(eventMapper::toResponse)
                .toList();
    };
}
