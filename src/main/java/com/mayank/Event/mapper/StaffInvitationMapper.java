package com.mayank.Event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.mayank.Event.domain.dto.StaffInvitationResponseDto;
import com.mayank.Event.domain.dto.StaffRequestResponseDto;
import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.StaffRequest;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StaffInvitationMapper {
	@Mapping(source = "event.id", target = "eventId")
	@Mapping(source = "organizer.id", target = "organizerId")
	StaffInvitationResponseDto toDto(StaffInvitation invitation);

	@Mapping(source = "event.id", target = "eventId")
	@Mapping(source = "event.name", target = "eventName")
	@Mapping(source = "requester.id", target = "requesterId")
	@Mapping(source = "requester.name", target = "requesterName")
	@Mapping(source = "requester.email", target = "requesterEmail")
	StaffRequestResponseDto toRequestDto(StaffRequest request);
}
