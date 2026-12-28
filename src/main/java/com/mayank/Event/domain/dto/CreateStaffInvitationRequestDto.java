package com.mayank.Event.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateStaffInvitationRequestDto(
		@NotBlank @Email String email) {
}
