package com.mayank.Event.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mayank.Event.domain.dto.TicketDetailsResponseDto;
import com.mayank.Event.domain.dto.TicketSummaryResponseDto;
import com.mayank.Event.domain.dto.TicketValidationRequestDto;
import com.mayank.Event.domain.dto.TicketValidationResponseDto;

public interface TicketService {
	void purchaseTicket(UUID purchaserId, UUID eventId, UUID ticketTypeId);

	Page<TicketSummaryResponseDto> listTickets(UUID purchaserId, Pageable pageable);

	TicketDetailsResponseDto getTicket(UUID purchaserId, UUID ticketId);

	byte[] getTicketQrCode(UUID purchaserId, UUID ticketId);

	TicketValidationResponseDto validateTicket(TicketValidationRequestDto request);

	TicketValidationResponseDto validateTicket(UUID validatorId, TicketValidationRequestDto request);
}
