package com.abraham.server.event.mapper;

import org.springframework.stereotype.Component;

import com.abraham.server.event.dto.CreateEventRequest;
import com.abraham.server.event.dto.EventResponse;
import com.abraham.server.event.dto.EventSummaryResponse;
import com.abraham.server.event.dto.UpdateEventRequest;
import com.abraham.server.event.entity.Event;

@Component
public class EventMapper {
    public EventResponse toEventResponse(Event event) {
        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),
            event.getLocation(),
            event.getMode(),
            event.getFee(),
            event.getStartDate(),
            event.getEndDate()
        );
    }

    public EventSummaryResponse toEventSummaryResponse(Event event) {
        return new EventSummaryResponse(
            event.getId(),
            event.getTitle(),
            event.getLocation(),
            event.getMode(),
            event.getStartDate(),
            event.getEndDate()
        );
    }

    public Event toEventEntity(CreateEventRequest request) {
        Event event = new Event();
        event.setTitle(request.title());
        event.setDescription(request.description());
        event.setLocation(request.location());
        event.setMode(request.mode());
        event.setFee(request.fee());
        event.setStartDate(request.startDate());
        event.setEndDate(request.endDate());
        return event;
    }

    public void updateEventFromRequest(UpdateEventRequest request, Event event) {
        if(request.title() != null) event.setTitle(request.title());
        if(request.description() != null) event.setDescription(request.description());
        if(request.location() != null) event.setLocation(request.location());
        if(request.mode() != null) event.setMode(request.mode());
        if(request.fee() != null) event.setFee(request.fee());
        if(request.startDate() != null) event.setStartDate(request.startDate());
        if(request.endDate() != null) event.setEndDate(request.endDate());
    }
}
