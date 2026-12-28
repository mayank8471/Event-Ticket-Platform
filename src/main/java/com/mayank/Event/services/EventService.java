package com.mayank.Event.services;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mayank.Event.domain.dto.OrganizerAnalyticsResponseDto;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.entities.Event;

public interface EventService {

	public Event createEvent(UUID organizerId ,CreateEventRequest event);
	
	Page<Event> listEventForOrganizer(UUID organizerId, Pageable pageable);
	
	Optional<Event> getEventForOrganizer(UUID organizerId, UUID id);
	
	Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event);
	
	void deleteEventForOrganizer(UUID organizerId, UUID id);
	
	Page<Event> listPublishedEvent(Pageable pageable);

	Page<Event> searchPublishedEvents(String query, Pageable pageable);

	Optional<Event> getPublishedEvent(UUID id);

	OrganizerAnalyticsResponseDto getOrganizerAnalytics(UUID organizerId);
	
}
