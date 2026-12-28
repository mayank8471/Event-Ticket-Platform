package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.dto.ListPublishedEventResponseDto;
import com.mayank.Event.domain.dto.PublishedEventDetailsResponseDto;
import com.mayank.Event.mapper.EventMapper;
import com.mayank.Event.services.EventService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

	
	private final EventService eventService;
	private final EventMapper eventMapper;
	
	@GetMapping
	public ResponseEntity<Page<ListPublishedEventResponseDto>> listPublishedEvent(
			@RequestParam(required = false) String q, Pageable pageable) {
		return ResponseEntity.ok(eventService.searchPublishedEvents(q, pageable)
				.map(eventMapper::toListPublishedEventResponseDto));
	}

	@GetMapping("/{eventId}")
	public ResponseEntity<PublishedEventDetailsResponseDto> getPublishedEvent(@PathVariable UUID eventId) {
		return eventService.getPublishedEvent(eventId)
				.map(eventMapper::toPublishedEventDetailsResponseDto)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}
}
