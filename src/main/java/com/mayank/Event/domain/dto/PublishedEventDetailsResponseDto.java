package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublishedEventDetailsResponseDto {
	private UUID id;
	private String name;
	private String description;
	private LocalDateTime start;
	private LocalDateTime end;
	private String venue;
	private List<PublishedEventTicketTypeResponseDto> ticketTypes = new ArrayList<>();
}
