package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.services.TicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/events/{eventId}/ticket-types/{ticketTypeId}/tickets")
@RequiredArgsConstructor
public class TicketPurchaseController {
	private final TicketService ticketService;

	@PostMapping
	public ResponseEntity<Void> purchaseTicket(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID eventId,
			@PathVariable UUID ticketTypeId) {
		ticketService.purchaseTicket(UUID.fromString(jwt.getSubject()), eventId, ticketTypeId);
		return ResponseEntity.status(HttpStatus.CREATED).build();
	}
}
