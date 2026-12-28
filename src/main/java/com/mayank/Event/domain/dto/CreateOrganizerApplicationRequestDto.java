package com.mayank.Event.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizerApplicationRequestDto(
		@NotBlank @Size(max = 150) String organizationName,
		@NotBlank @Size(max = 32) String contactNumber,
		@NotBlank @Size(max = 2000) String description) {
}
