package com.mayank.Event.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.StaffRequestStatus;
import com.mayank.Event.entities.StaffRequest;

public interface StaffRequestRepository extends JpaRepository<StaffRequest, UUID> {
	boolean existsByEvent_IdAndRequester_IdAndStatus(UUID eventId, UUID requesterId, StaffRequestStatus status);
	Optional<StaffRequest> findByIdAndEvent_Id(UUID requestId, UUID eventId);
	List<StaffRequest> findByEvent_IdOrderByCreatedAtDesc(UUID eventId);
	List<StaffRequest> findByRequester_IdOrderByCreatedAtDesc(UUID requesterId);
}
