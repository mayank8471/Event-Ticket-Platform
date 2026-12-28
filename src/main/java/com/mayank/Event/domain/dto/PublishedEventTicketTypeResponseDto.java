package com.mayank.Event.domain.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublishedEventTicketTypeResponseDto {
	private UUID id;
	private String name;
	private Double price;
	private String description;
}
