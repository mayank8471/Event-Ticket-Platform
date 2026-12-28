package com.mayank.Event.controllers;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mayank.Event.domain.OrganizerApplicationStatus;
import com.mayank.Event.domain.dto.CreateOrganizerApplicationRequestDto;
import com.mayank.Event.domain.dto.OrganizerApplicationResponseDto;
import com.mayank.Event.domain.dto.RejectOrganizerApplicationRequestDto;
import com.mayank.Event.mapper.OrganizerApplicationMapper;
import com.mayank.Event.services.OrganizerApplicationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OrganizerApplicationController {
	private final OrganizerApplicationService service;
	private final OrganizerApplicationMapper mapper;

	@PostMapping("/organizer-applications")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ResponseEntity<OrganizerApplicationResponseDto> submit(
			@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody CreateOrganizerApplicationRequestDto request) {
		var application = service.submit(UUID.fromString(jwt.getSubject()), request.organizationName(),
				request.contactNumber(), request.description());
		return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(application));
	}

	@GetMapping("/organizer-applications/me")
	@PreAuthorize("hasRole('CUSTOMER') or hasRole('ORGANIZER')")
	public ResponseEntity<OrganizerApplicationResponseDto> getMine(@AuthenticationPrincipal Jwt jwt) {
		return ResponseEntity.ok(mapper.toDto(service.getMyApplication(UUID.fromString(jwt.getSubject()))));
	}

	@GetMapping("/admin/organizer-applications")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Page<OrganizerApplicationResponseDto>> list(
			@RequestParam(required = false) OrganizerApplicationStatus status,
			Pageable pageable) {
		return ResponseEntity.ok(service.list(status, pageable).map(mapper::toDto));
	}

	@PatchMapping("/admin/organizer-applications/{applicationId}/approve")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<OrganizerApplicationResponseDto> approve(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID applicationId) {
		var application = service.approve(applicationId, UUID.fromString(jwt.getSubject()));
		return ResponseEntity.ok(mapper.toDto(application));
	}

	@PatchMapping("/admin/organizer-applications/{applicationId}/reject")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<OrganizerApplicationResponseDto> reject(
			@AuthenticationPrincipal Jwt jwt,
			@PathVariable UUID applicationId,
			@Valid @RequestBody(required = false) RejectOrganizerApplicationRequestDto request) {
		String reason = request == null ? null : request.reason();
		var application = service.reject(applicationId, UUID.fromString(jwt.getSubject()), reason);
		return ResponseEntity.ok(mapper.toDto(application));
	}
}
