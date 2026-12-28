package com.mayank.Event.services;

import java.util.List;
import java.util.UUID;

import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.StaffRequest;
import com.mayank.Event.entities.User;

public interface StaffInvitationService {
	StaffInvitation create(UUID organizerId, UUID eventId, String email);
	List<StaffInvitation> listForEvent(UUID organizerId, UUID eventId);
	List<StaffInvitation> listMine(UUID userId);
	StaffInvitation accept(String rawToken, UUID userId, String jwtEmail, boolean emailVerified);
	void revoke(UUID organizerId, UUID invitationId);
	void removeStaff(UUID organizerId, UUID eventId, UUID staffId);
	List<User> listEventStaff(UUID organizerId, UUID eventId);

	StaffRequest createRequest(UUID requesterId, UUID eventId, String message);
	List<StaffRequest> listMyRequests(UUID requesterId);
	List<StaffRequest> listRequestsForEvent(UUID organizerId, UUID eventId);
	StaffRequest approveRequest(UUID organizerId, UUID eventId, UUID requestId);
	StaffRequest rejectRequest(UUID organizerId, UUID eventId, UUID requestId);
}
