package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.mayank.Event.domain.OrganizerApplicationStatus;

public record OrganizerApplicationResponseDto(
		UUID id,
		UUID userId,
		String organizationName,
		String contactNumber,
		String description,
		OrganizerApplicationStatus status,
		String rejectionReason,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {
}
