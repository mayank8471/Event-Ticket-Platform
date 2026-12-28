package com.mayank.Event.services;

import java.util.List;
import java.util.UUID;

import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.User;

public interface StaffInvitationService {
	StaffInvitation create(UUID organizerId, UUID eventId, String email);
	List<StaffInvitation> listForEvent(UUID organizerId, UUID eventId);
	List<StaffInvitation> listMine(UUID userId);
	StaffInvitation accept(String rawToken, UUID userId, String jwtEmail, boolean emailVerified);
	void revoke(UUID organizerId, UUID invitationId);
	void removeStaff(UUID organizerId, UUID eventId, UUID staffId);
	List<User> listEventStaff(UUID organizerId, UUID eventId);
}
