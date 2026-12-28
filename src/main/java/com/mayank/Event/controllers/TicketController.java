package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.dto.TicketDetailsResponseDto;
import com.mayank.Event.domain.dto.TicketSummaryResponseDto;
import com.mayank.Event.services.TicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {
	private final TicketService ticketService;

	@GetMapping
	public ResponseEntity<Page<TicketSummaryResponseDto>> listTickets(
			@AuthenticationPrincipal Jwt jwt, Pageable pageable) {
		return ResponseEntity.ok(ticketService.listTickets(parseId(jwt), pageable));
	}

	@GetMapping("/{ticketId}")
	public ResponseEntity<TicketDetailsResponseDto> getTicket(
			@AuthenticationPrincipal Jwt jwt, @PathVariable UUID ticketId) {
		return ResponseEntity.ok(ticketService.getTicket(parseId(jwt), ticketId));
	}

	@GetMapping(value = "/{ticketId}/qr-codes", produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getTicketQrCode(
			@AuthenticationPrincipal Jwt jwt, @PathVariable UUID ticketId) {
		return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
				.body(ticketService.getTicketQrCode(parseId(jwt), ticketId));
	}

	private UUID parseId(Jwt jwt) {
		return UUID.fromString(jwt.getSubject());
	}
}
