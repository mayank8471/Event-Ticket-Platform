package com.mayank.Event.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.domain.OrganizerApplicationStatus;
import com.mayank.Event.entities.OrganizerApplication;
import com.mayank.Event.entities.User;
import com.mayank.Event.exceptions.KeycloakRoleException;
import com.mayank.Event.repository.OrganizerApplicationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;

class OrganizerApplicationServiceImplTest {
	private final OrganizerApplicationRepository applicationRepository = mock(OrganizerApplicationRepository.class);
	private final UserRepository userRepository = mock(UserRepository.class);
	private final KeycloakRoleService keycloakRoleService = mock(KeycloakRoleService.class);
	private final OrganizerApplicationServiceImpl service = new OrganizerApplicationServiceImpl(applicationRepository, userRepository, keycloakRoleService);

	@Test
	void customerCanSubmitApplication() {
		UUID userId = UUID.randomUUID();
		User user = new User();
		user.setId(userId);
		user.setRoles(new HashSet<>(java.util.Set.of(ApplicationRoleEnum.CUSTOMER)));
		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(applicationRepository.existsByUser_IdAndStatus(userId, OrganizerApplicationStatus.PENDING)).thenReturn(false);
		when(applicationRepository.save(org.mockito.ArgumentMatchers.any(OrganizerApplication.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		OrganizerApplication result = service.submit(userId, "Organization", "123456", "Description");

		assertEquals(OrganizerApplicationStatus.PENDING, result.getStatus());
		verify(applicationRepository).save(org.mockito.ArgumentMatchers.any(OrganizerApplication.class));
	}

	@Test
	void duplicatePendingApplicationIsRejected() {
		UUID userId = UUID.randomUUID();
		User user = new User();
		user.setId(userId);
		user.setRoles(new HashSet<>(java.util.Set.of(ApplicationRoleEnum.CUSTOMER)));
		when(userRepository.findById(userId)).thenReturn(Optional.of(user));
		when(applicationRepository.existsByUser_IdAndStatus(userId, OrganizerApplicationStatus.PENDING)).thenReturn(true);

		assertThrows(ResponseStatusException.class,
				() -> service.submit(userId, "Organization", "123456", "Description"));
	}

	@Test
	void approvalAddsOrganizerRoleAndUpdatesStatus() {
		UUID adminId = UUID.randomUUID();
		UUID applicantId = UUID.randomUUID();
		User applicant = new User();
		applicant.setId(applicantId);
		applicant.setRoles(new HashSet<>(java.util.Set.of(ApplicationRoleEnum.CUSTOMER)));
		OrganizerApplication application = OrganizerApplication.builder()
				.id(UUID.randomUUID()).user(applicant).status(OrganizerApplicationStatus.PENDING).build();
		when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));
		when(applicationRepository.save(application)).thenReturn(application);

		OrganizerApplication result = service.approve(application.getId(), adminId);

		assertEquals(OrganizerApplicationStatus.APPROVED, result.getStatus());
		assertEquals(true, applicant.getRoles().contains(ApplicationRoleEnum.ORGANIZER));
		verify(userRepository).save(applicant);
	}

	@Test
	void administratorCannotApproveOwnApplication() {
		UUID adminId = UUID.randomUUID();
		User applicant = new User();
		applicant.setId(adminId);
		applicant.setRoles(new HashSet<>(java.util.Set.of(ApplicationRoleEnum.CUSTOMER)));
		OrganizerApplication application = OrganizerApplication.builder()
				.id(UUID.randomUUID()).user(applicant).status(OrganizerApplicationStatus.PENDING).build();
		when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));

		assertThrows(ResponseStatusException.class, () -> service.approve(application.getId(), adminId));
	}

	@Test
	void approvalFailsWhenKeycloakRoleAssignmentFails() {
		UUID adminId = UUID.randomUUID();
		UUID applicantId = UUID.randomUUID();
		User applicant = new User();
		applicant.setId(applicantId);
		applicant.setRoles(new HashSet<>(java.util.Set.of(ApplicationRoleEnum.CUSTOMER)));
		OrganizerApplication application = OrganizerApplication.builder()
				.id(UUID.randomUUID()).user(applicant).status(OrganizerApplicationStatus.PENDING).build();
		when(applicationRepository.findById(application.getId())).thenReturn(Optional.of(application));
		org.mockito.Mockito.doThrow(new KeycloakRoleException("Unavailable", new RuntimeException()))
				.when(keycloakRoleService).assignRealmRole(applicantId, "ORGANIZER");

		assertThrows(ResponseStatusException.class, () -> service.approve(application.getId(), adminId));
		assertEquals(OrganizerApplicationStatus.PENDING, application.getStatus());
		assertEquals(false, applicant.getRoles().contains(ApplicationRoleEnum.ORGANIZER));
	}
}
