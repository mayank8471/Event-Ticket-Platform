package com.mayank.Event.repository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.TicketStatusEnum;
import com.mayank.Event.entities.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
	Page<Ticket> findByPurchaser_Id(UUID purchaserId, Pageable pageable);

	Optional<Ticket> findByIdAndPurchaser_Id(UUID ticketId, UUID purchaserId);

	long countByTicketType_IdAndStatus(UUID ticketTypeId, TicketStatusEnum status);

	List<Ticket> findByTicketType_Event_Organizer_IdAndStatus(UUID organizerId, TicketStatusEnum status);
}
