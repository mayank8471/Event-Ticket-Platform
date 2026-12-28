package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.mayank.Event.domain.EventStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventResponseDto {
	private UUID id;
	
	private String name;
	private LocalDateTime start;
	private LocalDateTime end;
	private String description;
	private String venue;
	private EventStatusEnum status;
	private LocalDateTime salesStart;
	private LocalDateTime salesEnd;
	private List<UpdateTicketTypeResponseDto> ticketTypes;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
