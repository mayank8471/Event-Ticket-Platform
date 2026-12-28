package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.dto.CreateEventReqDto;
import com.mayank.Event.domain.dto.CreateEventResponseDto;
import com.mayank.Event.domain.dto.GetEventDetailsResponseDto;
import com.mayank.Event.domain.dto.ListEventResponseDto;
import com.mayank.Event.domain.dto.OrganizerAnalyticsResponseDto;
import com.mayank.Event.domain.dto.UpdateEventReqDto;
import com.mayank.Event.domain.dto.UpdateEventResponseDto;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.entities.Event;
import com.mayank.Event.mapper.EventMapper;
import com.mayank.Event.services.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(path = "/api/v1/events")
@RequiredArgsConstructor
public class EventController {

	private final EventMapper eventMapper;
	private final EventService service;

	@PostMapping
	public ResponseEntity<CreateEventResponseDto> createEvent(

			@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateEventReqDto createEventReqDto) {

		CreateEventRequest createEventReq = eventMapper.fromDto(createEventReqDto);
		UUID userId = parseId(jwt);

		Event createdEvent = service.createEvent(userId, createEventReq);

		CreateEventResponseDto createdEventResponseDto = eventMapper.toDto(createdEvent);
		return new ResponseEntity<>(createdEventResponseDto, HttpStatus.CREATED);

	}

	@PutMapping("/{eventId}")
	public ResponseEntity<UpdateEventResponseDto> updateEvent(

			@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID eventId,
			@Valid @RequestBody UpdateEventReqDto updateEventReqDto) {
		UpdateEventRequest UpdateEventReq = eventMapper.fromDto(updateEventReqDto);
		
		UUID userId = parseId(jwt);
		
		Event updatedEvent = service.updateEventForOrganizer(userId,eventId, UpdateEventReq);
		
		UpdateEventResponseDto updateEventResponseDto = eventMapper.toUpdateEventResponseDto(updatedEvent);
		return new ResponseEntity<>(updateEventResponseDto, HttpStatus.OK);

	}
	@GetMapping
	public ResponseEntity<Page<ListEventResponseDto>> listEvents(@AuthenticationPrincipal Jwt jwt, Pageable pageable

	) {
		UUID userId = parseId(jwt);
		Page<Event> events = service.listEventForOrganizer(userId, pageable);

		return ResponseEntity.ok(events.map(event -> eventMapper.toListEventResponseDto(event)));
	}

	
	
	@DeleteMapping("/{eventId}")
    public ResponseEntity<Void> deletEvent(@PathVariable UUID eventId, @AuthenticationPrincipal Jwt jwt){
		UUID userId = parseId(jwt);
		
		service.deleteEventForOrganizer(userId, eventId);
		return ResponseEntity.noContent().build();
		
	}
	@GetMapping("/analytics")
	public ResponseEntity<OrganizerAnalyticsResponseDto> getAnalytics(@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(service.getOrganizerAnalytics(parseId(jwt)));
	}

	@GetMapping("/{eventId}")
	public ResponseEntity<GetEventDetailsResponseDto> getEvent(@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID eventId) {

		UUID userId = parseId(jwt);
		return service.getEventForOrganizer(userId, eventId)
				.map(event -> eventMapper.toGetEventDetailsResponseDto(event))
				.map(event -> ResponseEntity.ok(event))
				.orElse(ResponseEntity.notFound().build());
	}

	private UUID parseId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
