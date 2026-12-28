package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.mayank.Event.domain.EventStatusEnum;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateEventReqDto {
	@NotNull(message = "Event ID is required")
	private UUID id;
	@NotBlank(message = "Event name is required")
	private String name;
	
	private LocalDateTime start;
	
	private LocalDateTime end;
	
	private String description;
	
	@NotBlank(message = "Venue information is required")
	private String venue;
	
	@NotNull(message = "Event status must be provided")
	private EventStatusEnum status;
	
	private LocalDateTime salesStart;
	
	private LocalDateTime salesEnd;
	
	@NotNull(message = "Ticket types must be provided")
	@Valid
	private  List<UpdateTicketTypesReqDto> ticketTypes;
}
