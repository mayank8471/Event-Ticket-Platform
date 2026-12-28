package com.mayank.Event.services.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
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

import com.mayank.Event.domain.StaffInvitationStatus;
import com.mayank.Event.entities.Event;
import com.mayank.Event.entities.StaffInvitation;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.EventRepository;
import com.mayank.Event.repository.StaffInvitationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;
import com.mayank.Event.services.StaffInvitationEmailService;

class StaffInvitationServiceImplTest {
	private final StaffInvitationRepository invitationRepository = mock(StaffInvitationRepository.class);
	private final EventRepository eventRepository = mock(EventRepository.class);
	private final UserRepository userRepository = mock(UserRepository.class);
	private final KeycloakRoleService keycloakRoleService = mock(KeycloakRoleService.class);
	private final StaffInvitationEmailService emailService = mock(StaffInvitationEmailService.class);
	private final StaffInvitationServiceImpl service = new StaffInvitationServiceImpl(
			invitationRepository, eventRepository, userRepository, keycloakRoleService, emailService,
			"http://localhost:5173");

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
				() -> service.accept(rawToken, userId, "staff@example.com", true));
		verify(invitationRepository).save(invitation);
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
