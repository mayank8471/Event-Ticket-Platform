package com.mayank.Event.domain.dto;

import jakarta.validation.constraints.Size;

public record CreateStaffRequestDto(
		@Size(max = 500, message = "Message must be 500 characters or fewer") String message) {
}
