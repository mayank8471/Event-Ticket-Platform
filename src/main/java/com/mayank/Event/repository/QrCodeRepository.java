package com.mayank.Event.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mayank.Event.domain.QrCodeStatusEnum;
import com.mayank.Event.entities.QrCode;

public interface QrCodeRepository extends JpaRepository<QrCode, UUID> {
	Optional<QrCode> findByValue(String value);

	Optional<QrCode> findFirstByTicket_IdAndStatusOrderByCreatedAtDesc(UUID ticketId, QrCodeStatusEnum status);
}
