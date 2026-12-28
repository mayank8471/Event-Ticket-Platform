package com.mayank.Event.domain.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.mayank.Event.domain.TicketStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailsResponseDto {
	private UUID id;
	private TicketStatusEnum status;
	private Double price;
	private String description;
	private String eventName;
	private String eventVenue;
	private LocalDateTime eventStart;
	private LocalDateTime eventEnd;
}
