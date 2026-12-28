package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mayank.Event.domain.EventStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetEventDetailsResponseDto {

	private UUID id;
	private String name;
	private LocalDateTime start;
	private LocalDateTime end;
	private String description;
	private String venue;
	private EventStatusEnum status;
	private LocalDateTime salesStart;
	private LocalDateTime salesEnd;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private List<GetEventTicketTypesResponseDto>  ticketTypes = new ArrayList<>();

}
