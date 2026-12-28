package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.mayank.Event.domain.StaffRequestStatus;

public record StaffRequestResponseDto(
		UUID id,
		UUID eventId,
		String eventName,
		UUID requesterId,
		String requesterName,
		String requesterEmail,
		String message,
		StaffRequestStatus status,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
