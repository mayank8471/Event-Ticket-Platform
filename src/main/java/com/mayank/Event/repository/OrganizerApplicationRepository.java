package com.mayank.Event.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.OrganizerApplicationStatus;
import com.mayank.Event.entities.OrganizerApplication;

public interface OrganizerApplicationRepository extends JpaRepository<OrganizerApplication, UUID> {
	boolean existsByUser_IdAndStatus(UUID userId, OrganizerApplicationStatus status);
	Optional<OrganizerApplication> findTopByUser_IdOrderByCreatedAtDesc(UUID userId);
	Page<OrganizerApplication> findByStatus(OrganizerApplicationStatus status, Pageable pageable);
}
