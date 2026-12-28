package com.mayank.Event.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mayank.Event.domain.OrganizerApplicationStatus;
import com.mayank.Event.entities.OrganizerApplication;

public interface OrganizerApplicationService {
	OrganizerApplication submit(UUID userId, String organizationName, String contactNumber, String description);
	OrganizerApplication getMyApplication(UUID userId);
	Page<OrganizerApplication> list(OrganizerApplicationStatus status, Pageable pageable);
	OrganizerApplication approve(UUID applicationId, UUID adminUserId);
	OrganizerApplication reject(UUID applicationId, UUID adminUserId, String reason);
}
