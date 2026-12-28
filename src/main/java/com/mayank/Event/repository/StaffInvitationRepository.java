package com.mayank.Event.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.StaffInvitationStatus;
import com.mayank.Event.entities.StaffInvitation;

public interface StaffInvitationRepository extends JpaRepository<StaffInvitation, UUID> {
	boolean existsByEvent_IdAndEmailIgnoreCaseAndStatus(UUID eventId, String email, StaffInvitationStatus status);
	Optional<StaffInvitation> findByInvitationTokenHash(String tokenHash);
	Optional<StaffInvitation> findByIdAndOrganizer_Id(UUID invitationId, UUID organizerId);
	List<StaffInvitation> findByEmailIgnoreCaseAndStatus(String email, StaffInvitationStatus status);
	List<StaffInvitation> findByEvent_IdOrderByCreatedAtDesc(UUID eventId);
}
