package com.mayank.Event.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.TicketStatusEnum;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.domain.req.UpdateTicketTypeReq;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.TicketType;
import com.mayank.Event.exceptions.EventUpdateException;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.TicketRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.impl.EventServiceImpl;

class EventServiceImplTest {
	private final UserRepository userRepository = mock(UserRepository.class);
	private final EventRepository eventRepository = mock(EventRepository.class);
	private final TicketRepository ticketRepository = mock(TicketRepository.class);
	private final EventServiceImpl eventService = new EventServiceImpl(userRepository, eventRepository, ticketRepository);

	@Test
	void createEventRejectsEndBeforeStart() {
		CreateEventRequest request = new CreateEventRequest();
		request.setName("Test Event");
		request.setStart(LocalDateTime.of(2026, 12, 30, 12, 0));
		request.setEnd(LocalDateTime.of(2026, 12, 29, 12, 0));

		assertThrows(EventUpdateException.class, () -> eventService.createEvent(UUID.randomUUID(), request));
		verify(eventRepository, never()).save(any());
	}

	@Test
	void deleteEventRejectsWhenTicketsHaveBeenPurchased() {
		UUID organizerId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		UUID ticketTypeId = UUID.randomUUID();
		TicketType ticketType = new TicketType();
		ticketType.setId(ticketTypeId);
		Event event = new Event();
		event.setId(eventId);
		event.setTicketTypes(List.of(ticketType));

		when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(event));
		when(ticketRepository.countByTicketType_IdAndStatus(ticketTypeId, TicketStatusEnum.PURCHASED)).thenReturn(2L);

		assertThrows(EventUpdateException.class, () -> eventService.deleteEventForOrganizer(organizerId, eventId));
		verify(eventRepository, never()).delete(any());
	}

	@Test
	void updateEventRejectsCapacityBelowSoldCount() {
		UUID organizerId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		UUID ticketTypeId = UUID.randomUUID();
		TicketType existingTicketType = new TicketType();
		existingTicketType.setId(ticketTypeId);
		Event existingEvent = new Event();
		existingEvent.setId(eventId);
		existingEvent.setTicketTypes(new java.util.ArrayList<>(List.of(existingTicketType)));

		UpdateEventRequest request = new UpdateEventRequest();
		request.setId(eventId);
		request.setName("Updated");
		request.setVenue("Venue");
		request.setStatus(EventStatusEnum.PUBLISHED);
		UpdateTicketTypeReq ticketTypeReq = new UpdateTicketTypeReq(ticketTypeId, "GA", 50.0, "desc", 1);
		request.setTicketTypes(List.of(ticketTypeReq));

		when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(existingEvent));
		when(ticketRepository.countByTicketType_IdAndStatus(ticketTypeId, TicketStatusEnum.PURCHASED)).thenReturn(3L);

		assertThrows(EventUpdateException.class,
				() -> eventService.updateEventForOrganizer(organizerId, eventId, request));
		verify(eventRepository, never()).save(any());
	}

	@Test
	void searchPublishedEventsUsesFindByStatusWhenQueryIsBlank() {
		Pageable pageable = PageRequest.of(0, 4);
		Page<Event> expected = new PageImpl<>(List.of());
		when(eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable)).thenReturn(expected);

		Page<Event> result = eventService.searchPublishedEvents("   ", pageable);

		assertEquals(expected, result);
		verify(eventRepository).findByStatus(EventStatusEnum.PUBLISHED, pageable);
		verify(eventRepository, never()).searchPublishedEvents(any(), any(), any());
	}
}
