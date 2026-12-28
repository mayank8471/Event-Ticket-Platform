package com.mayank.Event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.mayank.Event.domain.dto.CreateEventReqDto;
import com.mayank.Event.domain.dto.CreateEventResponseDto;
import com.mayank.Event.domain.dto.CreateTicketTypeResponseDto;
import com.mayank.Event.domain.dto.CreateTicketTypesReqDto;
import com.mayank.Event.domain.dto.GetEventDetailsResponseDto;
import com.mayank.Event.domain.dto.GetEventTicketTypesResponseDto;
import com.mayank.Event.domain.dto.ListEventResponseDto;
import com.mayank.Event.domain.dto.ListPublishedEventResponseDto;
import com.mayank.Event.domain.dto.PublishedEventDetailsResponseDto;
import com.mayank.Event.domain.dto.PublishedEventTicketTypeResponseDto;
import com.mayank.Event.domain.dto.UpdateEventReqDto;
import com.mayank.Event.domain.dto.UpdateEventResponseDto;
import com.mayank.Event.domain.dto.UpdateTicketTypeResponseDto;
import com.mayank.Event.domain.dto.UpdateTicketTypesReqDto;
import com.mayank.Event.domain.dto.listEventTicketTypeResponseDto;
import com.mayank.Event.domain.req.CreateEventRequest;
import com.mayank.Event.domain.req.CreateTicketTypeReq;
import com.mayank.Event.domain.req.UpdateEventRequest;
import com.mayank.Event.domain.req.UpdateTicketTypeReq;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.TicketType;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

	CreateTicketTypeReq fromDto(CreateTicketTypesReqDto dto);
	
	CreateEventRequest fromDto(CreateEventReqDto dto);
	
	CreateEventResponseDto toDto(Event event);
	
	listEventTicketTypeResponseDto toDto(TicketType ticketTypes);
	
	ListEventResponseDto toListEventResponseDto(Event event);
	
	GetEventTicketTypesResponseDto toGetEventTicketTypesResponseDto(TicketType ticketTypes);
	
	GetEventDetailsResponseDto toGetEventDetailsResponseDto(Event event);
	
	UpdateTicketTypeReq fromDto(UpdateTicketTypesReqDto dto);
	
	UpdateEventRequest fromDto(UpdateEventReqDto dto);
	
	UpdateTicketTypeResponseDto toUpdateTicketTypeResponseDto(TicketType ticketTypes);
	
	UpdateEventResponseDto toUpdateEventResponseDto(Event event);
	
	ListPublishedEventResponseDto toListPublishedEventResponseDto(Event event);

	PublishedEventDetailsResponseDto toPublishedEventDetailsResponseDto(Event event);

	PublishedEventTicketTypeResponseDto toPublishedEventTicketTypeResponseDto(TicketType ticketType);
}
