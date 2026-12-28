package com.mayank.Event.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.QrCodeStatusEnum;
import com.mayank.Event.domain.TicketStatusEnum;
import com.mayank.Event.domain.TicketValidationMethod;
import com.mayank.Event.domain.TicketValidationStatusEnum;
import com.mayank.Event.domain.dto.TicketDetailsResponseDto;
import com.mayank.Event.domain.dto.TicketSummaryResponseDto;
import com.mayank.Event.domain.dto.TicketTypeSummaryResponseDto;
import com.mayank.Event.domain.dto.TicketValidationRequestDto;
import com.mayank.Event.domain.dto.TicketValidationResponseDto;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.QrCode;
import com.mayank.Event.entities.Ticket;
import com.mayank.Event.entities.TicketType;
import com.mayank.Event.entities.TicketValidation;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.QrCodeRepository;
import com.mayank.Event.repository.TicketRepository;
import com.mayank.Event.repository.TicketTypeRepository;
import com.mayank.Event.repository.TicketValidationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.TicketService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {
	private static final int QR_IMAGE_SIZE = 320;

	private final UserRepository userRepository;
	private final TicketRepository ticketRepository;
	private final TicketTypeRepository ticketTypeRepository;
	private final QrCodeRepository qrCodeRepository;
	private final TicketValidationRepository ticketValidationRepository;

	@Override
	@Transactional
	public void purchaseTicket(UUID purchaserId, UUID eventId, UUID ticketTypeId) {
		User purchaser = userRepository.findById(purchaserId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Purchaser is not provisioned"));
		TicketType ticketType = ticketTypeRepository.findForPurchase(eventId, ticketTypeId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket type not found"));
		Event event = ticketType.getEvent();
		LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

		if (event.getStatus() != EventStatusEnum.PUBLISHED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Tickets are only available for published events");
		}
		if (event.getSalesStart() != null && now.isBefore(event.getSalesStart())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket sales have not started");
		}
		if (event.getSalesEnd() != null && now.isAfter(event.getSalesEnd())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket sales have ended");
		}
		if (event.getEnd() != null && now.isAfter(event.getEnd())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This event has already ended");
		}

		Integer capacity = ticketType.getTotalAvailable();
		if (capacity != null && ticketRepository.countByTicketType_IdAndStatus(ticketTypeId,
				TicketStatusEnum.PURCHASED) >= capacity) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This ticket type is sold out");
		}

		Ticket ticket = new Ticket();
		ticket.setStatus(TicketStatusEnum.PURCHASED);
		ticket.setTicketType(ticketType);
		ticket.setPurchaser(purchaser);
		ticketRepository.save(ticket);

		QrCode qrCode = new QrCode();
		qrCode.setValue(UUID.randomUUID().toString());
		qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
		qrCode.setTicket(ticket);
		qrCodeRepository.save(qrCode);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<TicketSummaryResponseDto> listTickets(UUID purchaserId, Pageable pageable) {
		return ticketRepository.findByPurchaser_Id(purchaserId, pageable).map(this::toSummary);
	}

	@Override
	@Transactional(readOnly = true)
	public TicketDetailsResponseDto getTicket(UUID purchaserId, UUID ticketId) {
		Ticket ticket = findOwnedTicket(purchaserId, ticketId);
		TicketType ticketType = ticket.getTicketType();
		Event event = ticketType.getEvent();
		return new TicketDetailsResponseDto(ticket.getId(), ticket.getStatus(), ticketType.getPrice(),
				ticketType.getDescription(), event.getName(), event.getVenue(), event.getStart(), event.getEnd());
	}

	@Override
	@Transactional
	public byte[] getTicketQrCode(UUID purchaserId, UUID ticketId) {
		Ticket ticket = findOwnedTicket(purchaserId, ticketId);
		QrCode qrCode = qrCodeRepository
				.findFirstByTicket_IdAndStatusOrderByCreatedAtDesc(ticketId, QrCodeStatusEnum.ACTIVE)
				.orElseGet(() -> createQrCode(ticket));
		return renderQrCode(qrCode.getValue());
	}

	@Override
	@Transactional
	public TicketValidationResponseDto validateTicket(UUID validatorId, TicketValidationRequestDto request) {
		Ticket ticket = resolveTicket(request);
		if (ticket == null) {
			return new TicketValidationResponseDto(request.getId(), TicketValidationStatusEnum.INVALID);
		}

		Event event = ticket.getTicketType().getEvent();
		User validator = userRepository.findById(validatorId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Validator is not provisioned"));
		boolean isOwner = event.getOrganizer() != null && event.getOrganizer().getId().equals(validatorId);
		boolean isAssignedStaff = validator.getStaffingEvents().stream()
				.anyMatch(staffEvent -> staffEvent.getId().equals(event.getId()));
		if (!isOwner && !isAssignedStaff) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Validator is not assigned to this event");
		}

		QrCode qrCode = request.getMethod() == TicketValidationMethod.QR_SCAN
				? qrCodeRepository.findByValue(request.getId()).orElse(null)
				: null;
		TicketValidationStatusEnum status = getValidationStatus(ticket, qrCode);
		TicketValidation validation = new TicketValidation();
		validation.setTicket(ticket);
		validation.setValidationMethod(request.getMethod());
		validation.setStatus(status);
		ticketValidationRepository.save(validation);

		if (status == TicketValidationStatusEnum.VALID && qrCode != null) {
			qrCode.setStatus(QrCodeStatusEnum.EXPIRED);
			qrCodeRepository.save(qrCode);
		}
		return new TicketValidationResponseDto(ticket.getId().toString(), status);
	}

	@Override
	@Transactional
	public TicketValidationResponseDto validateTicket(TicketValidationRequestDto request) {
		Ticket ticket = resolveTicket(request);
		if (ticket == null) {
			return new TicketValidationResponseDto(request.getId(), TicketValidationStatusEnum.INVALID);
		}
		QrCode qrCode = request.getMethod() == TicketValidationMethod.QR_SCAN
				? qrCodeRepository.findByValue(request.getId()).orElse(null)
				: null;
		TicketValidationStatusEnum status = getValidationStatus(ticket, qrCode);
		TicketValidation validation = new TicketValidation();
		validation.setTicket(ticket);
		validation.setValidationMethod(request.getMethod());
		validation.setStatus(status);
		ticketValidationRepository.save(validation);
		if (status == TicketValidationStatusEnum.VALID && qrCode != null) {
			qrCode.setStatus(QrCodeStatusEnum.EXPIRED);
			qrCodeRepository.save(qrCode);
		}
		return new TicketValidationResponseDto(ticket.getId().toString(), status);
	}

	private Ticket findOwnedTicket(UUID purchaserId, UUID ticketId) {
		return ticketRepository.findByIdAndPurchaser_Id(ticketId, purchaserId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
	}

	private TicketSummaryResponseDto toSummary(Ticket ticket) {
		TicketType ticketType = ticket.getTicketType();
		return new TicketSummaryResponseDto(ticket.getId(), ticket.getStatus(),
				new TicketTypeSummaryResponseDto(ticketType.getId(), ticketType.getName(), ticketType.getPrice()));
	}

	private QrCode createQrCode(Ticket ticket) {
		QrCode qrCode = new QrCode();
		qrCode.setValue(UUID.randomUUID().toString());
		qrCode.setStatus(QrCodeStatusEnum.ACTIVE);
		qrCode.setTicket(ticket);
		return qrCodeRepository.save(qrCode);
	}

	private TicketValidationStatusEnum getValidationStatus(Ticket ticket, QrCode qrCode) {
		if (ticket.getStatus() != TicketStatusEnum.PURCHASED) {
			return TicketValidationStatusEnum.INVALID;
		}
		if (qrCode != null && qrCode.getStatus() != QrCodeStatusEnum.ACTIVE) {
			return TicketValidationStatusEnum.EXPIRED;
		}
		LocalDateTime eventEnd = ticket.getTicketType().getEvent().getEnd();
		if (eventEnd != null && LocalDateTime.now(ZoneOffset.UTC).isAfter(eventEnd)) {
			return TicketValidationStatusEnum.EXPIRED;
		}
		if (ticketValidationRepository.existsByTicket_IdAndStatus(ticket.getId(), TicketValidationStatusEnum.VALID)) {
			return TicketValidationStatusEnum.INVALID;
		}
		return TicketValidationStatusEnum.VALID;
	}

	private byte[] renderQrCode(String value) {
		try {
			BitMatrix matrix = new QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, QR_IMAGE_SIZE, QR_IMAGE_SIZE);
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			MatrixToImageWriter.writeToStream(matrix, "PNG", output);
			return output.toByteArray();
		} catch (WriterException | IOException exception) {
			throw new IllegalStateException("Unable to generate ticket QR code", exception);
		}
	}

	private Ticket resolveTicket(TicketValidationRequestDto request) {
		if (request.getMethod() == TicketValidationMethod.QR_SCAN) {
			return qrCodeRepository.findByValue(request.getId())
					.map(QrCode::getTicket)
					.orElse(null);
		}
		try {
			return ticketRepository.findById(UUID.fromString(request.getId())).orElse(null);
		} catch (IllegalArgumentException exception) {
			return null;
		}
	}
}
