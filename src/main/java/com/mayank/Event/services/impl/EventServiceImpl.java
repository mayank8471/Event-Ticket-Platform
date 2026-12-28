package com.mayank.Event.services.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.TicketStatusEnum;
import com.mayank.Event.domain.dto.BookingReportDto;
import com.mayank.Event.domain.dto.EventSalesDto;
import com.mayank.Event.domain.dto.OrganizerAnalyticsResponseDto;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.domain.req.UpdateTicketTypeReq;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.Ticket;
import com.mayank.Event.entities.TicketType;
import com.mayank.Event.entities.User;
import com.mayank.Event.exceptions.EventNotFoundException;
import com.mayank.Event.exceptions.EventUpdateException;
import com.mayank.Event.exceptions.TicketTypeNotFoundException;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.TicketRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.EventService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {
	private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

	private final UserRepository userRepo;
	private final EventRepository eventRepo;
	private final TicketRepository ticketRepo;

	@Override
	public Page<Event> listEventForOrganizer(UUID organizerId, Pageable pageable) {
		return eventRepo.findByOrganizerId(organizerId, pageable);
	}

	@Override
	public Optional<Event> getEventForOrganizer(UUID organizerId, UUID id) {
		return eventRepo.findByIdAndOrganizerId(id, organizerId);
	}

	@Override
	@Transactional
	public void deleteEventForOrganizer(UUID organizerId, UUID eventId) {
		getEventForOrganizer(organizerId, eventId).ifPresent(event -> {
			boolean hasPurchasedTickets = event.getTicketTypes().stream()
					.anyMatch(ticketType -> ticketType.getId() != null
							&& ticketRepo.countByTicketType_IdAndStatus(
									ticketType.getId(), TicketStatusEnum.PURCHASED) > 0);
			if (hasPurchasedTickets) {
				throw new EventUpdateException("Events with purchased tickets cannot be deleted");
			}
			eventRepo.delete(event);
		});
	}

	@Override
	@Transactional
	public Event updateEventForOrganizer(UUID organizerId, UUID id, UpdateEventRequest event) {
		if (event.getId() == null) {
			throw new EventUpdateException("Event ID cannot be null");
		}
		if (!event.getId().equals(id)) {
			throw new EventUpdateException("Cannot update the given event ID");
		}
		validateDates(event.getStart(), event.getEnd(), event.getSalesStart(), event.getSalesEnd());

		Event existingEvent = eventRepo.findByIdAndOrganizerId(id, organizerId)
				.orElseThrow(() -> new EventNotFoundException(String.format("Event with '%s' does not exist", id)));
		existingEvent.setName(event.getName());
		existingEvent.setStart(event.getStart());
		existingEvent.setEnd(event.getEnd());
		existingEvent.setVenue(event.getVenue());
		existingEvent.setStatus(event.getStatus());
		existingEvent.setSalesStart(event.getSalesStart());
		existingEvent.setSalesEnd(event.getSalesEnd());
		existingEvent.setDescription(event.getDescription());

		Set<UUID> reqTicketTypeIDs = event.getTicketTypes().stream()
				.map(UpdateTicketTypeReq::getId)
				.filter(ticketTypeId -> ticketTypeId != null)
				.collect(Collectors.toSet());

		List<TicketType> removedTicketTypes = existingEvent.getTicketTypes().stream()
				.filter(existingTicketType -> !reqTicketTypeIDs.contains(existingTicketType.getId()))
				.toList();
		if (removedTicketTypes.stream().anyMatch(ticketType -> !ticketType.getTickets().isEmpty()
				|| (ticketType.getId() != null
						&& ticketRepo.countByTicketType_IdAndStatus(
								ticketType.getId(), TicketStatusEnum.PURCHASED) > 0))) {
			throw new EventUpdateException("Ticket types with issued tickets cannot be removed");
		}
		existingEvent.getTicketTypes().removeAll(removedTicketTypes);

		Map<UUID, TicketType> existingTicketTypeIndex = existingEvent.getTicketTypes().stream()
				.collect(Collectors.toMap(TicketType::getId, Function.identity()));

		for (UpdateTicketTypeReq ticketType : event.getTicketTypes()) {
			if (ticketType.getId() == null) {
				TicketType ticketTypeToCreate = new TicketType();
				ticketTypeToCreate.setName(ticketType.getName());
				ticketTypeToCreate.setDescription(ticketType.getDescription());
				ticketTypeToCreate.setPrice(ticketType.getPrice());
				ticketTypeToCreate.setTotalAvailable(ticketType.getTotalAvailable());
				ticketTypeToCreate.setEvent(existingEvent);
				existingEvent.getTicketTypes().add(ticketTypeToCreate);
			} else if (existingTicketTypeIndex.containsKey(ticketType.getId())) {
				if (ticketType.getTotalAvailable() != null) {
					long soldCount = ticketRepo.countByTicketType_IdAndStatus(
							ticketType.getId(), TicketStatusEnum.PURCHASED);
					if (ticketType.getTotalAvailable() < soldCount) {
						throw new EventUpdateException(
								"Ticket capacity cannot be less than the number of tickets already sold");
					}
				}
				TicketType existingTicketType = existingTicketTypeIndex.get(ticketType.getId());
				existingTicketType.setName(ticketType.getName());
				existingTicketType.setPrice(ticketType.getPrice());
				existingTicketType.setDescription(ticketType.getDescription());
				existingTicketType.setTotalAvailable(ticketType.getTotalAvailable());
			} else {
				throw new TicketTypeNotFoundException(
						String.format("Ticket type with id %s does not exist", ticketType.getId()));
			}
		}

		return eventRepo.save(existingEvent);
	}

	@Override
	@Transactional
	public Event createEvent(UUID organizerId, CreateEventRequest event) {
		validateDates(event.getStart(), event.getEnd(), event.getSalesStart(), event.getSalesEnd());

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
		return eventRepo.findByStatus(EventStatusEnum.PUBLISHED, pageable);
	}

	@Override
	public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
		String normalizedQuery = query == null ? null : query.trim();
		if (normalizedQuery == null || normalizedQuery.isEmpty()) {
			return eventRepo.findByStatus(EventStatusEnum.PUBLISHED, pageable);
		}
		return eventRepo.searchPublishedEvents(EventStatusEnum.PUBLISHED, normalizedQuery, pageable);
	}

	@Override
	public Optional<Event> getPublishedEvent(UUID id) {
		return eventRepo.findByIdAndStatus(id, EventStatusEnum.PUBLISHED);
	}

	@Override
	@Transactional(readOnly = true)
	public OrganizerAnalyticsResponseDto getOrganizerAnalytics(UUID organizerId) {
		List<Event> events = eventRepo.findByOrganizerId(organizerId);
		List<Ticket> purchasedTickets = ticketRepo.findByTicketType_Event_Organizer_IdAndStatus(
				organizerId, TicketStatusEnum.PURCHASED);

		Map<UUID, Long> soldByTicketType = new HashMap<>();
		Map<UUID, Long> soldByEvent = new HashMap<>();
		Map<UUID, Double> revenueByEvent = new HashMap<>();
		Map<String, long[]> dailyCounts = new TreeMap<>();
		Map<String, double[]> dailyRevenue = new TreeMap<>();
		Map<String, long[]> monthlyCounts = new TreeMap<>();
		Map<String, double[]> monthlyRevenue = new TreeMap<>();

		double totalRevenue = 0.0;
		for (Ticket ticket : purchasedTickets) {
			TicketType tt = ticket.getTicketType();
			if (tt == null || tt.getEvent() == null) {
				continue;
			}
			double price = tt.getPrice() == null ? 0.0 : tt.getPrice();
			totalRevenue += price;

			if (tt.getId() != null) {
				soldByTicketType.merge(tt.getId(), 1L, Long::sum);
			}
			UUID eventId = tt.getEvent().getId();
			if (eventId != null) {
				soldByEvent.merge(eventId, 1L, Long::sum);
				revenueByEvent.merge(eventId, price, Double::sum);
			}
			if (ticket.getCreatedAt() != null) {
				String day = ticket.getCreatedAt().format(DAY_FORMAT);
				dailyCounts.computeIfAbsent(day, k -> new long[1])[0]++;
				dailyRevenue.computeIfAbsent(day, k -> new double[1])[0] += price;

				String month = ticket.getCreatedAt().format(MONTH_FORMAT);
				monthlyCounts.computeIfAbsent(month, k -> new long[1])[0]++;
				monthlyRevenue.computeIfAbsent(month, k -> new double[1])[0] += price;
			}
		}

		int totalAvailable = 0;
		List<EventSalesDto> eventSales = new ArrayList<>();
		for (Event event : events) {
			int eventAvailable = 0;
			for (TicketType tt : event.getTicketTypes()) {
				if (tt.getTotalAvailable() != null) {
					long soldForType = tt.getId() == null ? 0L : soldByTicketType.getOrDefault(tt.getId(), 0L);
					eventAvailable += (int) Math.max(0L, tt.getTotalAvailable() - soldForType);
				}
			}
			totalAvailable += eventAvailable;
			eventSales.add(EventSalesDto.builder()
					.eventId(event.getId().toString())
					.eventName(event.getName())
					.ticketsSold(soldByEvent.getOrDefault(event.getId(), 0L))
					.availableTickets(eventAvailable)
					.revenue(revenueByEvent.getOrDefault(event.getId(), 0.0))
					.build());
		}

		List<BookingReportDto> dailyBookings = dailyCounts.entrySet().stream()
				.map(entry -> BookingReportDto.builder()
						.period(entry.getKey())
						.tickets(entry.getValue()[0])
						.revenue(dailyRevenue.getOrDefault(entry.getKey(), new double[1])[0])
						.build())
				.toList();

		List<BookingReportDto> monthlyBookings = monthlyCounts.entrySet().stream()
				.map(entry -> BookingReportDto.builder()
						.period(entry.getKey())
						.tickets(entry.getValue()[0])
						.revenue(monthlyRevenue.getOrDefault(entry.getKey(), new double[1])[0])
						.build())
				.toList();

		return OrganizerAnalyticsResponseDto.builder()
				.totalEvents(events.size())
				.ticketsSold(purchasedTickets.size())
				.totalRevenue(totalRevenue)
				.availableTickets(totalAvailable)
				.eventSales(eventSales)
				.dailyBookings(dailyBookings)
				.monthlyBookings(monthlyBookings)
				.build();
	}

	private void validateDates(
			LocalDateTime start,
			LocalDateTime end,
			LocalDateTime salesStart,
			LocalDateTime salesEnd) {
		if (start != null && end != null && end.isBefore(start)) {
			throw new EventUpdateException("Event end time cannot be before start time");
		}
		if (salesStart != null && salesEnd != null && salesEnd.isBefore(salesStart)) {
			throw new EventUpdateException("Ticket sales end time cannot be before sales start time");
		}
	}
}
