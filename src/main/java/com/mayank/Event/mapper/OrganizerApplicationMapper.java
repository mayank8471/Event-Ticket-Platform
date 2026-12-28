package com.mayank.Event.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.mayank.Event.domain.dto.OrganizerApplicationResponseDto;
import com.mayank.Event.entities.OrganizerApplication;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrganizerApplicationMapper {
	@Mapping(source = "user.id", target = "userId")
	OrganizerApplicationResponseDto toDto(OrganizerApplication application);
}
