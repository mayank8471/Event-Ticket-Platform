package com.mayank.Event.domain.req;


import com.mayank.Event.entities.Event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTicketTypeReq {

	private String name;
	private Double price;
	private String description;
	private Integer totalAvailable;
}
