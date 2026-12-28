package com.mayank.Event.domain.dto;

import java.util.UUID;

import com.mayank.Event.domain.TicketStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketSummaryResponseDto {
	private UUID id;
	private TicketStatusEnum status;
	private TicketTypeSummaryResponseDto ticketType;
}
