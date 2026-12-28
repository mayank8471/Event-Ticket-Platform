package com.mayank.Event.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mayank.Event.entities.TicketType;

import jakarta.persistence.LockModeType;

public interface TicketTypeRepository extends JpaRepository<TicketType, UUID> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT ticketType FROM TicketType ticketType JOIN FETCH ticketType.event "
			+ "WHERE ticketType.id = :ticketTypeId AND ticketType.event.id = :eventId")
	Optional<TicketType> findForPurchase(@Param("eventId") UUID eventId,
			@Param("ticketTypeId") UUID ticketTypeId);
}
