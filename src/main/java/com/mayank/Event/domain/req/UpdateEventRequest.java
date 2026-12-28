package com.mayank.Event.domain.req;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.entities.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventRequest {
	private UUID id;
	private String name;
	private LocalDateTime start;
	private LocalDateTime end;
	private String description;
	private String venue;
	private EventStatusEnum status;
	private LocalDateTime salesStart;
	private LocalDateTime salesEnd;
	private List<UpdateTicketTypeReq> ticketTypes = new ArrayList<>();
}
