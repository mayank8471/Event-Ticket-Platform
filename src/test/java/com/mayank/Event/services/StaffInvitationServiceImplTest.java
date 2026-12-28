package com.mayank.Event.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.domain.EventStatusEnum;
import com.mayank.Event.domain.StaffInvitationStatus;
import com.mayank.Event.domain.StaffRequestStatus;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.StaffRequest;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.StaffInvitationRepository;
import com.mayank.Event.repository.StaffRequestRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;
import com.mayank.Event.services.StaffInvitationEmailService;

class StaffInvitationServiceImplTest {
	private final StaffInvitationRepository invitationRepository = mock(StaffInvitationRepository.class);
	private final StaffRequestRepository requestRepository = mock(StaffRequestRepository.class);
	private final EventRepository eventRepository = mock(EventRepository.class);
	private final UserRepository userRepository = mock(UserRepository.class);
	private final KeycloakRoleService keycloakRoleService = mock(KeycloakRoleService.class);
	private final StaffInvitationEmailService emailService = mock(StaffInvitationEmailService.class);
	private final StaffInvitationServiceImpl service = new StaffInvitationServiceImpl(
			invitationRepository, requestRepository, eventRepository, userRepository,
			keycloakRoleService, emailService, "http://localhost:5173");

	@Test
	void duplicatePendingInvitationIsRejected() {
		UUID organizerId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		Event event = new Event();
		event.setId(eventId);
		event.setName("Conference");
		when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(event));
		when(invitationRepository.existsByEvent_IdAndEmailIgnoreCaseAndStatus(eventId, "staff@example.com", StaffInvitationStatus.PENDING))
				.thenReturn(true);

		assertThrows(ResponseStatusException.class,
				() -> service.create(organizerId, eventId, "staff@example.com"));
	}

	@Test
	void expiredInvitationCannotBeAccepted() {
		UUID userId = UUID.randomUUID();
		String rawToken = "expired-token";
		StaffInvitation invitation = StaffInvitation.builder()
				.id(UUID.randomUUID())
				.email("staff@example.com")
				.status(StaffInvitationStatus.PENDING)
				.expiresAt(LocalDateTime.now().minusMinutes(1))
				.invitationTokenHash(sha256(rawToken))
				.build();
		when(invitationRepository.findByInvitationTokenHash(sha256(rawToken))).thenReturn(Optional.of(invitation));

		assertThrows(ResponseStatusException.class,
				() -> service.accept(rawToken, userId, "staff@example.com", false));
		verify(invitationRepository).save(invitation);
	}

	@Test
	void invitationCanBeAcceptedWithoutEmailVerification() {
		UUID userId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		String rawToken = "valid-token";
		Event event = new Event();
		event.setId(eventId);
		event.setStaff(new ArrayList<>());
		User staff = new User();
		staff.setId(userId);
		staff.setEmail("staff@example.com");
		staff.setRoles(new HashSet<>());
		staff.setStaffingEvents(new ArrayList<>());
		StaffInvitation invitation = StaffInvitation.builder()
				.id(UUID.randomUUID())
				.email("staff@example.com")
				.event(event)
				.status(StaffInvitationStatus.PENDING)
				.expiresAt(LocalDateTime.now().plusHours(1))
				.invitationTokenHash(sha256(rawToken))
				.build();
		when(invitationRepository.findByInvitationTokenHash(sha256(rawToken))).thenReturn(Optional.of(invitation));
		when(userRepository.findById(userId)).thenReturn(Optional.of(staff));
		when(userRepository.save(staff)).thenReturn(staff);
		when(invitationRepository.save(invitation)).thenReturn(invitation);

		StaffInvitation accepted = service.accept(rawToken, userId, "staff@example.com", false);

		assertEquals(StaffInvitationStatus.ACCEPTED, accepted.getStatus());
		assertTrue(staff.getRoles().contains(ApplicationRoleEnum.STAFF));
		assertTrue(event.getStaff().contains(staff));
	}

	@Test
	void invitationEmailMismatchIsRejected() {
		UUID userId = UUID.randomUUID();
		String rawToken = "mismatch-token";
		Event event = new Event();
		event.setStaff(new ArrayList<>());
		StaffInvitation invitation = StaffInvitation.builder()
				.id(UUID.randomUUID())
				.email("intended@example.com")
				.event(event)
				.status(StaffInvitationStatus.PENDING)
				.expiresAt(LocalDateTime.now().plusHours(1))
				.invitationTokenHash(sha256(rawToken))
				.build();
		when(invitationRepository.findByInvitationTokenHash(sha256(rawToken))).thenReturn(Optional.of(invitation));

		assertThrows(ResponseStatusException.class,
				() -> service.accept(rawToken, userId, "other@example.com", true));
	}

	@Test
	void userCanCreateStaffRequestAndOrganizerCanApprove() {
		UUID organizerId = UUID.randomUUID();
		UUID requesterId = UUID.randomUUID();
		UUID eventId = UUID.randomUUID();
		UUID requestId = UUID.randomUUID();
		User organizer = new User();
		organizer.setId(organizerId);
		User requester = new User();
		requester.setId(requesterId);
		requester.setEmail("helper@example.com");
		requester.setRoles(new HashSet<>());
		requester.setStaffingEvents(new ArrayList<>());
		Event event = new Event();
		event.setId(eventId);
		event.setName("Tech Summit");
		event.setOrganizer(organizer);
		event.setStaff(new ArrayList<>());

		when(eventRepository.findByIdAndStatus(eventId, EventStatusEnum.PUBLISHED)).thenReturn(Optional.of(event));
		when(eventRepository.findByIdAndOrganizerId(eventId, organizerId)).thenReturn(Optional.of(event));
		when(userRepository.findById(requesterId)).thenReturn(Optional.of(requester));
		when(requestRepository.existsByEvent_IdAndRequester_IdAndStatus(eventId, requesterId, StaffRequestStatus.PENDING))
				.thenReturn(false);
		when(requestRepository.save(any(StaffRequest.class))).thenAnswer(inv -> {
			StaffRequest req = inv.getArgument(0);
			if (req.getId() == null) req.setId(requestId);
			return req;
		});

		StaffRequest created = service.createRequest(requesterId, eventId, "Happy to scan QR codes");
		assertEquals(StaffRequestStatus.PENDING, created.getStatus());

		when(requestRepository.findByIdAndEvent_Id(requestId, eventId)).thenReturn(Optional.of(created));
		when(userRepository.save(requester)).thenReturn(requester);

		StaffRequest approved = service.approveRequest(organizerId, eventId, requestId);
		assertEquals(StaffRequestStatus.APPROVED, approved.getStatus());
		assertTrue(event.getStaff().contains(requester));
		assertTrue(requester.getRoles().contains(ApplicationRoleEnum.STAFF));
	}

	private static String sha256(String value) {
		try {
			var digest = java.security.MessageDigest.getInstance("SHA-256");
			var bytes = digest.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			var result = new StringBuilder();
			for (byte b : bytes) result.append(String.format("%02x", b));
			return result.toString();
		} catch (Exception exception) {
			throw new IllegalStateException(exception);
		}
	}
}
