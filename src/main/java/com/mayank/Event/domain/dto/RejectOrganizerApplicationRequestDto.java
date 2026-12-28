package com.mayank.Event.domain.dto;

import jakarta.validation.constraints.Size;

public record RejectOrganizerApplicationRequestDto(
		@Size(max = 1000) String reason) {
}
