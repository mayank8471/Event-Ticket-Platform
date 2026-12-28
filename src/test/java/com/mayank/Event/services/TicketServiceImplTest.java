package com.mayank.Event.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.QrCodeStatusEnum;
import com.mayank.Event.domain.TicketStatusEnum;
import com.mayank.Event.domain.TicketValidationMethod;
import com.mayank.Event.domain.TicketValidationStatusEnum;
import com.mayank.Event.domain.dto.TicketValidationRequestDto;
import com.mayank.Event.domain.dto.TicketValidationResponseDto;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.QrCode;
import com.mayank.Event.entities.Ticket;
import com.mayank.Event.entities.TicketType;
import com.mayank.Event.entities.TicketValidation;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.QrCodeRepository;
import com.mayank.Event.repository.TicketRepository;
import com.mayank.Event.repository.TicketTypeRepository;
import com.mayank.Event.repository.TicketValidationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.impl.TicketServiceImpl;

import static org.mockito.Mockito.mock;

class TicketServiceImplTest {
	private final UserRepository userRepository = mock(UserRepository.class);
	private final TicketRepository ticketRepository = mock(TicketRepository.class);
	private final TicketTypeRepository ticketTypeRepository = mock(TicketTypeRepository.class);
	private final QrCodeRepository qrCodeRepository = mock(QrCodeRepository.class);
	private final TicketValidationRepository ticketValidationRepository = mock(TicketValidationRepository.class);
	private final TicketServiceImpl ticketService = new TicketServiceImpl(userRepository, ticketRepository,
			ticketTypeRepository, qrCodeRepository, ticketValidationRepository);

	@Test
	void purchaseCreatesTicketAndActiveQrCode() {
		UUID purchaserId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		UUID ticketTypeId = UUID.randomUUID();
		User purchaser = new User();
		purchaser.setId(purchaserId);
		Event event = new Event();
		event.setId(eventId);
		event.setStatus(EventStatusEnum.PUBLISHED);
		TicketType ticketType = new TicketType();
		ticketType.setId(ticketTypeId);
		ticketType.setEvent(event);

		when(userRepository.findById(purchaserId)).thenReturn(Optional.of(purchaser));
		when(ticketTypeRepository.findForPurchase(eventId, ticketTypeId)).thenReturn(Optional.of(ticketType));
		when(ticketRepository.countByTicketType_IdAndStatus(ticketTypeId, TicketStatusEnum.PURCHASED)).thenReturn(0L);

		ticketService.purchaseTicket(purchaserId, eventId, ticketTypeId);

		verify(ticketRepository).save(any(Ticket.class));
		verify(qrCodeRepository).save(any(QrCode.class));
	}

	@Test
	void purchaseRejectsSoldOutTicketType() {
		UUID purchaserId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		UUID ticketTypeId = UUID.randomUUID();
		User purchaser = new User();
		Event event = new Event();
		event.setStatus(EventStatusEnum.PUBLISHED);
		TicketType ticketType = new TicketType();
		ticketType.setId(ticketTypeId);
		ticketType.setEvent(event);
		ticketType.setTotalAvailable(1);

		when(userRepository.findById(purchaserId)).thenReturn(Optional.of(purchaser));
		when(ticketTypeRepository.findForPurchase(eventId, ticketTypeId)).thenReturn(Optional.of(ticketType));
		when(ticketRepository.countByTicketType_IdAndStatus(ticketTypeId, TicketStatusEnum.PURCHASED)).thenReturn(1L);

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> ticketService.purchaseTicket(purchaserId, eventId, ticketTypeId));

		assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
	}

	@Test
	void validatingActiveQrCodeReturnsValidAndExpiresCode() {
		UUID ticketId = UUID.randomUUID();
		TicketType ticketType = new TicketType();
		Event event = new Event();
		event.setEnd(LocalDateTime.now(ZoneOffset.UTC).plusDays(1));
		ticketType.setEvent(event);
		Ticket ticket = new Ticket();
		ticket.setId(ticketId);
		ticket.setStatus(TicketStatusEnum.PURCHASED);
		ticket.setTicketType(ticketType);
		QrCode qrCode = new QrCode();
		qrCode.setValue("qr-token");
		qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
		qrCode.setTicket(ticket);

		when(qrCodeRepository.findByValue("qr-token")).thenReturn(Optional.of(qrCode));
		when(ticketValidationRepository.existsByTicket_IdAndStatus(ticketId, TicketValidationStatusEnum.VALID))
				.thenReturn(false);

		TicketValidationResponseDto response = ticketService.validateTicket(
				new TicketValidationRequestDto("qr-token", TicketValidationMethod.QR_SCAN));

		assertEquals(ticketId.toString(), response.getTicketId());
		assertEquals(TicketValidationStatusEnum.VALID, response.getStatus());
		assertEquals(QrCodeStatusEnum.EXPIRED, qrCode.getStatus());
		verify(ticketValidationRepository).save(any(TicketValidation.class));
	}

	@Test
	void assignedStaffCanValidateTicketsForTheirEvent() {
		UUID validatorId = UUID.randomUUID();
		UUID ticketId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		User validator = new User();
		validator.setId(validatorId);
		Event event = new Event();
		event.setId(eventId);
		event.setEnd(LocalDateTime.now(ZoneOffset.UTC).plusDays(1));
		event.setStaff(new java.util.ArrayList<>());
		validator.setStaffingEvents(new java.util.ArrayList<>(java.util.List.of(event)));
		TicketType ticketType = new TicketType();
		ticketType.setEvent(event);
		Ticket ticket = new Ticket();
		ticket.setId(ticketId);
		ticket.setStatus(TicketStatusEnum.PURCHASED);
		ticket.setTicketType(ticketType);
		when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
		when(userRepository.findById(validatorId)).thenReturn(Optional.of(validator));
		when(ticketValidationRepository.existsByTicket_IdAndStatus(ticketId, TicketValidationStatusEnum.VALID))
				.thenReturn(false);

		TicketValidationResponseDto response = ticketService.validateTicket(validatorId,
				new TicketValidationRequestDto(ticketId.toString(), TicketValidationMethod.MANUAL));

		assertEquals(TicketValidationStatusEnum.VALID, response.getStatus());
	}

	@Test
	void unassignedStaffCannotValidateTicketsForAnotherEvent() {
		UUID validatorId = UUID.randomUUID();
		UUID ticketId = UUID.randomUUID();
		User validator = new User();
		validator.setId(validatorId);
		validator.setStaffingEvents(new java.util.ArrayList<>());
		Event event = new Event();
		event.setId(UUID.randomUUID());
		event.setEnd(LocalDateTime.now(ZoneOffset.UTC).plusDays(1));
		TicketType ticketType = new TicketType();
		ticketType.setEvent(event);
		Ticket ticket = new Ticket();
		ticket.setId(ticketId);
		ticket.setStatus(TicketStatusEnum.PURCHASED);
		ticket.setTicketType(ticketType);
		when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(ticket));
		when(userRepository.findById(validatorId)).thenReturn(Optional.of(validator));

		assertThrows(ResponseStatusException.class, () -> ticketService.validateTicket(validatorId,
				new TicketValidationRequestDto(ticketId.toString(), TicketValidationMethod.MANUAL)));
	}
}
