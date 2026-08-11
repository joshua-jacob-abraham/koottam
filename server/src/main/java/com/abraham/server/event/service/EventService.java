package com.abraham.server.event.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; 

import com.abraham.server.event.dto.CreateEventRequest;
import com.abraham.server.event.dto.EventResponse;
import com.abraham.server.event.dto.EventSummaryResponse;
import com.abraham.server.event.dto.UpdateEventRequest;
import com.abraham.server.event.entity.Event;
import com.abraham.server.event.mapper.EventMapper;
import com.abraham.server.event.repository.EventRepository;
import com.abraham.server.exception.ResourceNotFoundException;
import com.abraham.server.team.repository.TeamRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {
    private final TeamRepository teamRepository;
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    private void validateEventDates(Event event) { 
        LocalDate start = event.getStartDate();
        LocalDate end = event.getEndDate();
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
    }

    @Transactional 
    public EventResponse createEvent(CreateEventRequest request) {
        Event event = eventMapper.toEventEntity(request);
        validateEventDates(event); 
        
        Event savedEvent = eventRepository.save(event);
        return eventMapper.toEventResponse(savedEvent);
    }

    public List<EventSummaryResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(eventMapper::toEventSummaryResponse)
                .toList();
    }

    public EventResponse getEvent(UUID id){
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + id));
        return eventMapper.toEventResponse(event);
    }

    @Transactional 
    public EventResponse updateEvent(UUID id, UpdateEventRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with id: " + id));

        eventMapper.updateEventFromRequest(request, event);
        validateEventDates(event); 

        Event updatedEvent = eventRepository.save(event);
        return eventMapper.toEventResponse(updatedEvent);
    }

    @Transactional
    public void deleteEvent(UUID id) {
        Event event = eventRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        boolean hasActiveTeams = teamRepository.existsByEventId(id);
        if (hasActiveTeams) {
            throw new IllegalArgumentException(
                "Cannot delete event '" + event.getTitle() + "' because teams are already registered for it."
            );
        }
        eventRepository.deleteById(id);
    }
}
