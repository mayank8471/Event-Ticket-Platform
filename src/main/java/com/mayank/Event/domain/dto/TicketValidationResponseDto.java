package com.mayank.Event.domain.dto;

import com.mayank.Event.domain.TicketValidationStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketValidationResponseDto {
	private String ticketId;
	private TicketValidationStatusEnum status;
}
