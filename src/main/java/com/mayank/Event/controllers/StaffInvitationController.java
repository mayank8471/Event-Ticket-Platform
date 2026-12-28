package com.mayank.Event.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.dto.CreateStaffInvitationRequestDto;
import com.mayank.Event.domain.dto.EventStaffResponseDto;
import com.mayank.Event.domain.dto.StaffInvitationResponseDto;
import com.mayank.Event.mapper.StaffInvitationMapper;
import com.mayank.Event.services.StaffInvitationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StaffInvitationController {
	private final StaffInvitationService service;
	private final StaffInvitationMapper mapper;

	@PostMapping("/events/{eventId}/staff/invitations")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<StaffInvitationResponseDto> create(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID eventId,
			@Valid @RequestBody CreateStaffInvitationRequestDto request) {
		var invitation = service.create(UUID.fromString(jwt.getSubject()), eventId, request.email());
		return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(invitation));
	}

	@GetMapping("/events/{eventId}/staff")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<List<EventStaffResponseDto>> listStaff(
			@AuthenticationPrincipal Jwt jwt, @PathVariable UUID eventId) {
		var users = service.listEventStaff(UUID.fromString(jwt.getSubject()), eventId);
		var result = users.stream()
				.map(user -> new EventStaffResponseDto(user.getId(), user.getName(), user.getEmail()))
				.toList();
		return ResponseEntity.ok(result);
	}

	@GetMapping("/staff/invitations/me")
	@PreAuthorize("hasRole('CUSTOMER') or hasRole('STAFF')")
	public ResponseEntity<List<StaffInvitationResponseDto>> listMine(@AuthenticationPrincipal Jwt jwt) {
		var result = service.listMine(UUID.fromString(jwt.getSubject())).stream().map(mapper::toDto).toList();
		return ResponseEntity.ok(result);
	}

	@PostMapping("/staff/invitations/{token}/accept")
	public ResponseEntity<StaffInvitationResponseDto> accept(
			@AuthenticationPrincipal Jwt jwt, @PathVariable String token) {
		Boolean emailVerified = jwt.getClaimAsBoolean("email_verified");
		var invitation = service.accept(token, UUID.fromString(jwt.getSubject()),
				jwt.getClaimAsString("email"), emailVerified != null && emailVerified);
		return ResponseEntity.ok(mapper.toDto(invitation));
	}

	@DeleteMapping("/events/{eventId}/staff/{staffId}")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<Void> removeStaff(@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID eventId, @PathVariable UUID staffId) {
		service.removeStaff(UUID.fromString(jwt.getSubject()), eventId, staffId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/staff/invitations/{invitationId}")
	@PreAuthorize("hasRole('ORGANIZER')")
	public ResponseEntity<Void> revoke(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID invitationId) {
		service.revoke(UUID.fromString(jwt.getSubject()), invitationId);
		return ResponseEntity.noContent().build();
	}
}
