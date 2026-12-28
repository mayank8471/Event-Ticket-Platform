package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.dto.TicketValidationRequestDto;
import com.mayank.Event.domain.dto.TicketValidationResponseDto;
import com.mayank.Event.services.TicketService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/ticket-validations")
@RequiredArgsConstructor
public class TicketValidationController {
	private final TicketService ticketService;

	@PostMapping
	public ResponseEntity<TicketValidationResponseDto> validateTicket(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody TicketValidationRequestDto request) {
		return ResponseEntity.ok(ticketService.validateTicket(UUID.fromString(jwt.getSubject()), request));
	}
}
