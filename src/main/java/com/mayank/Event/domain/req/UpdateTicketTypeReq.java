package com.mayank.Event.domain.req;


import java.util.UUID;

import com.mayank.Event.entities.Event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTicketTypeReq {
	private UUID id;
	private String name;
	private Double price;
	private String description;
	private Integer totalAvailable;
}
