package com.mayank.Event.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.TicketValidationStatusEnum;
import com.mayank.Event.entities.TicketValidation;

public interface TicketValidationRepository extends JpaRepository<TicketValidation, UUID> {
	boolean existsByTicket_IdAndStatus(UUID ticketId, TicketValidationStatusEnum status);
}
