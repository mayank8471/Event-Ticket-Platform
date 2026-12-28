package com.mayank.Event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.mayank.Event.domain.dto.StaffInvitationResponseDto;
import com.mayank.Event.entities.StaffInvitation;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StaffInvitationMapper {
	@Mapping(source = "event.id", target = "eventId")
	@Mapping(source = "organizer.id", target = "organizerId")
	StaffInvitationResponseDto toDto(StaffInvitation invitation);
}
