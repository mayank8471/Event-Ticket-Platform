package com.mayank.Event.services.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.StaffInvitationStatus;
import com.mayank.Event.domain.StaffRequestStatus;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.StaffRequest;
import com.mayank.Event.entities.User;
import com.mayank.Event.exceptions.KeycloakRoleException;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.StaffInvitationRepository;
import com.mayank.Event.repository.StaffRequestRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;
import com.mayank.Event.services.StaffInvitationEmailService;
import com.mayank.Event.services.StaffInvitationService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class StaffInvitationServiceImpl implements StaffInvitationService {
	private final StaffInvitationRepository invitationRepository;
	private final StaffRequestRepository requestRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final KeycloakRoleService keycloakRoleService;
	private final StaffInvitationEmailService emailService;
	private final String frontendBaseUrl;
	private final SecureRandom secureRandom = new SecureRandom();

	public StaffInvitationServiceImpl(StaffInvitationRepository invitationRepository,
			StaffRequestRepository requestRepository,
			EventRepository eventRepository,
			UserRepository userRepository,
			KeycloakRoleService keycloakRoleService,
			StaffInvitationEmailService emailService,
			@Value("${app.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
		this.invitationRepository = invitationRepository;
		this.requestRepository = requestRepository;
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.keycloakRoleService = keycloakRoleService;
		this.emailService = emailService;
		this.frontendBaseUrl = frontendBaseUrl.replaceAll("/$", "");
	}

	@Override
	@Transactional
	public StaffInvitation create(UUID organizerId, UUID eventId, String email) {
		Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Event not found or not owned by organizer"));
		String normalizedEmail = email.trim().toLowerCase();
		if (invitationRepository.existsByEvent_IdAndEmailIgnoreCaseAndStatus(
				eventId, normalizedEmail, StaffInvitationStatus.PENDING)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"An active invitation already exists for this email and event");
		}

		byte[] random = new byte[32];
		secureRandom.nextBytes(random);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
		User organizer = userRepository.findById(organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
						"Organizer is not provisioned"));

		StaffInvitation invitation = StaffInvitation.builder()
				.email(normalizedEmail)
				.event(event)
				.organizer(organizer)
				.invitationTokenHash(hash(rawToken))
				.status(StaffInvitationStatus.PENDING)
				.expiresAt(LocalDateTime.now().plusHours(48))
				.build();
		invitation = invitationRepository.save(invitation);

		String invitationLink = frontendBaseUrl + "/staff/invitations/" + rawToken;
		try {
			emailService.sendStaffInvitation(normalizedEmail, event.getName(), invitationLink);
		} catch (RuntimeException exception) {
			log.warn("Could not send staff invitation email to {} (SMTP may not be configured): {}",
					normalizedEmail, exception.getMessage());
		}
		return invitation;
	}

	@Override
	@Transactional(readOnly = true)
	public List<StaffInvitation> listForEvent(UUID organizerId, UUID eventId) {
		if (eventRepository.findByIdAndOrganizerId(eventId, organizerId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Event not found or not owned by organizer");
		}
		return invitationRepository.findByEvent_IdOrderByCreatedAtDesc(eventId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<StaffInvitation> listMine(UUID userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not provisioned"));
		return invitationRepository.findByEmailIgnoreCaseAndStatus(user.getEmail(), StaffInvitationStatus.PENDING);
	}

	@Override
	@Transactional
	public StaffInvitation accept(String rawToken, UUID userId, String jwtEmail, boolean emailVerified) {
		if (jwtEmail == null || jwtEmail.isBlank()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account email is not available");
		}

		StaffInvitation invitation = invitationRepository.findByInvitationTokenHash(hash(rawToken))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid invitation token"));
		if (invitation.getStatus() == StaffInvitationStatus.ACCEPTED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Invitation has already been accepted");
		}
		if (invitation.getStatus() == StaffInvitationStatus.REVOKED) {
			throw new ResponseStatusException(HttpStatus.GONE, "Invitation was revoked");
		}
		if (invitation.getStatus() != StaffInvitationStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.GONE, "Invitation is no longer active");
		}
		if (LocalDateTime.now().isAfter(invitation.getExpiresAt())) {
			invitation.setStatus(StaffInvitationStatus.EXPIRED);
			invitationRepository.save(invitation);
			throw new ResponseStatusException(HttpStatus.GONE, "Invitation has expired");
		}
		if (!invitation.getEmail().equalsIgnoreCase(jwtEmail.trim())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invitation belongs to a different email address");
		}

		User staff = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not provisioned"));
		if (!staff.getEmail().equalsIgnoreCase(jwtEmail.trim())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Authenticated account email does not match the invitation");
		}

		assignStaffToEvent(staff, invitation.getEvent());
		invitation.setStatus(StaffInvitationStatus.ACCEPTED);
		invitation.setAcceptedAt(LocalDateTime.now());
		return invitationRepository.save(invitation);
	}

	@Override
	@Transactional
	public void revoke(UUID organizerId, UUID invitationId) {
		StaffInvitation invitation = invitationRepository.findByIdAndOrganizer_Id(invitationId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation not found"));
		if (invitation.getStatus() != StaffInvitationStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending invitations can be revoked");
		}
		invitation.setStatus(StaffInvitationStatus.REVOKED);
		invitationRepository.save(invitation);
	}

	@Override
	@Transactional
	public void removeStaff(UUID organizerId, UUID eventId, UUID staffId) {
		Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Event not found or not owned by organizer"));
		User staff = userRepository.findById(staffId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member not found"));
		if (!staff.getStaffingEvents().contains(event)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff member is not assigned to this event");
		}
		staff.getStaffingEvents().remove(event);
		event.getStaff().remove(staff);
		userRepository.save(staff);
		if (staff.getStaffingEvents().isEmpty()) {
			staff.getRoles().remove(ApplicationRoleEnum.STAFF);
			try {
				keycloakRoleService.removeRealmRole(staff.getId(), "STAFF");
			} catch (KeycloakRoleException exception) {
				log.warn("Could not remove STAFF role in Keycloak for user {}: {}",
						staff.getId(), exception.getMessage());
			}
			userRepository.save(staff);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> listEventStaff(UUID organizerId, UUID eventId) {
		Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Event not found or not owned by organizer"));
		return List.copyOf(event.getStaff());
	}

	@Override
	@Transactional
	public StaffRequest createRequest(UUID requesterId, UUID eventId, String message) {
		Event event = eventRepository.findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Published event not found"));
		User requester = userRepository.findById(requesterId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not provisioned"));

		if (event.getOrganizer() != null && event.getOrganizer().getId().equals(requesterId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"You are already the organizer of this event");
		}
		if (requester.getStaffingEvents().stream().anyMatch(e -> e.getId().equals(eventId))) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"You are already assigned as staff for this event");
		}
		if (requestRepository.existsByEvent_IdAndRequester_IdAndStatus(
				eventId, requesterId, StaffRequestStatus.PENDING)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"You already have a pending staff request for this event");
		}

		String trimmedMessage = message == null || message.isBlank() ? null : message.trim();
		StaffRequest request = StaffRequest.builder()
				.event(event)
				.requester(requester)
				.message(trimmedMessage)
				.status(StaffRequestStatus.PENDING)
				.build();
		return requestRepository.save(request);
	}

	@Override
	@Transactional(readOnly = true)
	public List<StaffRequest> listMyRequests(UUID requesterId) {
		return requestRepository.findByRequester_IdOrderByCreatedAtDesc(requesterId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<StaffRequest> listRequestsForEvent(UUID organizerId, UUID eventId) {
		if (eventRepository.findByIdAndOrganizerId(eventId, organizerId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Event not found or not owned by organizer");
		}
		return requestRepository.findByEvent_IdOrderByCreatedAtDesc(eventId);
	}

	@Override
	@Transactional
	public StaffRequest approveRequest(UUID organizerId, UUID eventId, UUID requestId) {
		Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Event not found or not owned by organizer"));
		StaffRequest request = requestRepository.findByIdAndEvent_Id(requestId, eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff request not found"));
		if (request.getStatus() == StaffRequestStatus.APPROVED) {
			return request;
		}
		if (request.getStatus() != StaffRequestStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending requests can be approved");
		}

		assignStaffToEvent(request.getRequester(), event);
		request.setStatus(StaffRequestStatus.APPROVED);
		return requestRepository.save(request);
	}

	@Override
	@Transactional
	public StaffRequest rejectRequest(UUID organizerId, UUID eventId, UUID requestId) {
		if (eventRepository.findByIdAndOrganizerId(eventId, organizerId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Event not found or not owned by organizer");
		}
		StaffRequest request = requestRepository.findByIdAndEvent_Id(requestId, eventId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff request not found"));
		if (request.getStatus() == StaffRequestStatus.REJECTED) {
			return request;
		}
		if (request.getStatus() != StaffRequestStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending requests can be rejected");
		}

		request.setStatus(StaffRequestStatus.REJECTED);
		return requestRepository.save(request);
	}

	private void assignStaffToEvent(User staff, Event event) {
		boolean alreadyStaffRole = staff.getRoles().contains(ApplicationRoleEnum.STAFF);
		if (!alreadyStaffRole) {
			staff.getRoles().add(ApplicationRoleEnum.STAFF);
			try {
				keycloakRoleService.assignRealmRole(staff.getId(), "STAFF");
			} catch (KeycloakRoleException exception) {
				log.warn("Could not assign STAFF role in Keycloak for user {}: {}",
						staff.getId(), exception.getMessage());
			}
		}
		if (!staff.getStaffingEvents().contains(event)) {
			staff.getStaffingEvents().add(event);
		}
		if (!event.getStaff().contains(staff)) {
			event.getStaff().add(staff);
		}
		userRepository.save(staff);
	}

	private static String hash(String rawToken) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] value = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(value.length * 2);
			for (byte b : value) {
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to hash invitation token", exception);
		}
	}
}
