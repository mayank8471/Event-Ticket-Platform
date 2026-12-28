package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.mayank.Event.domain.StaffInvitationStatus;

public record StaffInvitationResponseDto(
		UUID id,
		String email,
		UUID eventId,
		UUID organizerId,
		StaffInvitationStatus status,
		LocalDateTime expiresAt,
		LocalDateTime acceptedAt,
		LocalDateTime createdAt) {
}
