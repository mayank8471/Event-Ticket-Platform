package com.mayank.Event.services.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.domain.req.UpdateTicketTypeReq;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.TicketType;
import com.mayank.Event.entities.User;
import com.mayank.Event.exceptions.EventNotFoundException;
import com.mayank.Event.exceptions.EventUpdateException;
import com.mayank.Event.exceptions.TicketTypeNotFoundException;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.EventService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

	private final UserRepository userRepo;
	private final EventRepository eventRepo;

	@Override
	public Page<Event> listEventForOrganizer(UUID organizerId, Pageable pageable) {

		return eventRepo.findByOrganizerId(organizerId, pageable);
	}

	@Override
	public Optional<Event> getEventForOrganizer(UUID organizerId, UUID id) {

		return eventRepo.findByIdAndOrganizerId(id, organizerId);
	}

	
	@Override
	public void deleteEventForOrganizer(UUID organizerId, UUID eventId) {
		getEventForOrganizer(organizerId, eventId).ifPresent(eventRepo::delete);
		
	}
	
	@Override
	@Transactional
	public Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event) {
		if (event.getId() == null) {
			throw new EventUpdateException("Event ID cannot be null");
		}

		if (!event.getId().equals(id)) {
			throw new EventUpdateException("Cannot Update the given event Id");
		}

		Event existingEvent = eventRepo.findByIdAndOrganizerId(id, organizerId)
				.orElseThrow(() -> new EventNotFoundException(String.format("Event with '%s' does not Exist", id)));
		existingEvent.setName(event.getName());
		existingEvent.setStart(event.getStart());
		existingEvent.setEnd(event.getEnd());
		existingEvent.setVenue(event.getVenue());
		existingEvent.setStatus(event.getStatus());
		existingEvent.setSalesStart(event.getSalesStart());
		existingEvent.setSalesEnd(event.getSalesEnd());
		existingEvent.setDescription(event.getDescription());

		Set<UUID> reqTicketTypeIDs = event.getTicketTypes().stream()
								.map(ticketTypes -> ticketTypes.getId())
								.filter(ticketTypes ->  ticketTypes != null)
								.collect(Collectors.toSet());
		
		List<TicketType> removedTicketTypes = existingEvent.getTicketTypes().stream()
				.filter(existingTicketType -> !reqTicketTypeIDs.contains(existingTicketType.getId()))
				.toList();
		if (removedTicketTypes.stream().anyMatch(ticketType -> !ticketType.getTickets().isEmpty())) {
			throw new EventUpdateException("Ticket types with issued tickets cannot be removed");
		}
		existingEvent.getTicketTypes().removeAll(removedTicketTypes);
		
		Map<UUID, TicketType> existingTicketTypeIndex = existingEvent.getTicketTypes().stream().collect(Collectors.toMap(TicketType::getId, Function.identity()));
		
		for(UpdateTicketTypeReq ticketType : event.getTicketTypes()) {
			
			if(null == ticketType.getId()) {
				TicketType ticketTypeToCreate = new TicketType();

				ticketTypeToCreate.setName(ticketType.getName());
				ticketTypeToCreate.setDescription(ticketType.getDescription());
				ticketTypeToCreate.setPrice(ticketType.getPrice());
				ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
				ticketTypeToCreate.setEvent(existingEvent);
				existingEvent.getTicketTypes().add(ticketTypeToCreate);
				
			}else if(existingTicketTypeIndex.containsKey(ticketType.getId())) {
				TicketType existingTicketType = existingTicketTypeIndex.get(ticketType.getId());
				existingTicketType.setName(ticketType.getName());
				existingTicketType.setPrice(ticketType.getPrice());
				existingTicketType.setDescription(ticketType.getDescription());
				existingTicketType.setTotalAvailable(ticketType.getTotalAvailable());
				
			}else {
				throw new TicketTypeNotFoundException(String.format("Ticket type with id %s does not exist", ticketType.getId()));
			}
		}
		
		return eventRepo.save(existingEvent);
	}

	@Override
	@Transactional
	public Event createEvent(UUID organizerId, CreateEventRequest event) {
		User organizer = userRepo.findById(organizerId).orElseThrow(
				() -> new UsernameNotFoundException(String.format("User with ID '%s' not found", organizerId)));
		Event eventToCreate = new Event();

		List<TicketType> ticketTypes = event.getTicketTypes().stream().map(ticketType -> {
			TicketType ticketTypeToCreate = new TicketType();

			ticketTypeToCreate.setName(ticketType.getName());
			ticketTypeToCreate.setDescription(ticketType.getDescription());
			ticketTypeToCreate.setPrice(ticketType.getPrice());
			ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
			ticketTypeToCreate.setEvent(eventToCreate);
			return ticketTypeToCreate;

		}).toList();

		eventToCreate.setName(event.getName());
		eventToCreate.setStart(event.getStart());
		eventToCreate.setEnd(event.getEnd());
		eventToCreate.setDescription(event.getDescription());
		eventToCreate.setVenue(event.getVenue());
		eventToCreate.setStatus(event.getStatus());
		eventToCreate.setSalesStart(event.getSalesStart());
		eventToCreate.setSalesEnd(event.getSalesEnd());
		eventToCreate.setOrganizer(organizer);
		eventToCreate.setTicketTypes(ticketTypes);

		return eventRepo.save(eventToCreate);

	}
	
	@Override
	public Page<Event> listPublishedEvent(Pageable pageable) {
		Page<Event> page = eventRepo.findByStatus(EventStatusEnum.PUBLISHED, pageable);
		return page;
	}

	@Override
	public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
		String normalizedQuery = query == null ? null : query.trim();
		return eventRepo.searchPublishedEvents(EventStatusEnum.PUBLISHED, normalizedQuery, pageable);
	}

	@Override
	public Optional<Event> getPublishedEvent(UUID id) {
		return eventRepo.findByIdAndStatus(id, EventStatusEnum.PUBLISHED);
	}
}
