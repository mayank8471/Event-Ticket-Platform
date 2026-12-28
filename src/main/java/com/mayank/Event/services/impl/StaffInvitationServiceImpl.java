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
import com.mayank.Event.domain.StaffInvitationStatus;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.StaffInvitationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;
import com.mayank.Event.services.StaffInvitationEmailService;
import com.mayank.Event.services.StaffInvitationService;

@Service
public class StaffInvitationServiceImpl implements StaffInvitationService {
	private final StaffInvitationRepository invitationRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final KeycloakRoleService keycloakRoleService;
	private final StaffInvitationEmailService emailService;
	private final String frontendBaseUrl;
	private final SecureRandom secureRandom = new SecureRandom();

	public StaffInvitationServiceImpl(StaffInvitationRepository invitationRepository,
			EventRepository eventRepository,
			UserRepository userRepository,
			KeycloakRoleService keycloakRoleService,
			StaffInvitationEmailService emailService,
			@Value("${app.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
		this.invitationRepository = invitationRepository;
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
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not owned by organizer"));
		String normalizedEmail = email.trim().toLowerCase();
		if (invitationRepository.existsByEvent_IdAndEmailIgnoreCaseAndStatus(eventId, normalizedEmail, StaffInvitationStatus.PENDING)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "An active invitation already exists for this email and event");
		}

		byte[] random = new byte[32];
		secureRandom.nextBytes(random);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
		User organizer = userRepository.findById(organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Organizer is not provisioned"));

		StaffInvitation invitation = StaffInvitation.builder()
				.email(normalizedEmail)
				.event(event)
				.organizer(organizer)
				.invitationTokenHash(hash(rawToken))
				.status(StaffInvitationStatus.PENDING)
				.expiresAt(LocalDateTime.now().plusHours(48))
				.build();
		invitation = invitationRepository.save(invitation);

		emailService.sendStaffInvitation(normalizedEmail, event.getName(),
				frontendBaseUrl + "/staff/invitations/" + rawToken);
		return invitation;
	}

	@Override
	@Transactional(readOnly = true)
	public List<StaffInvitation> listForEvent(UUID organizerId, UUID eventId) {
		if (eventRepository.findByIdAndOrganizerId(eventId, organizerId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not owned by organizer");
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
		if (!emailVerified) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A verified email address is required");
		}
		if (jwtEmail == null || jwtEmail.isBlank()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invitation email is not available");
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
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Authenticated account email does not match the invitation");
		}

		boolean alreadyStaffRole = staff.getRoles().contains(ApplicationRoleEnum.STAFF);
		if (!alreadyStaffRole) {
			keycloakRoleService.assignRealmRole(staff.getId(), "STAFF");
			staff.getRoles().add(ApplicationRoleEnum.STAFF);
		}
		if (!staff.getStaffingEvents().contains(invitation.getEvent())) {
			staff.getStaffingEvents().add(invitation.getEvent());
			invitation.getEvent().getStaff().add(staff);
		}
		staff = userRepository.save(staff);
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
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not owned by organizer"));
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
			keycloakRoleService.removeRealmRole(staff.getId(), "STAFF");
			userRepository.save(staff);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> listEventStaff(UUID organizerId, UUID eventId) {
		Event event = eventRepository.findByIdAndOrganizerId(eventId, organizerId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not owned by organizer"));
		return List.copyOf(event.getStaff());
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
