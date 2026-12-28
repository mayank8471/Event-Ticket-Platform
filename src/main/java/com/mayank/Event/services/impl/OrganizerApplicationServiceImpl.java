package com.mayank.Event.services.impl;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.domain.OrganizerApplicationStatus;
import com.mayank.Event.entities.OrganizerApplication;
import com.mayank.Event.entities.User;
import com.mayank.Event.exceptions.KeycloakRoleException;
import com.mayank.Event.repository.OrganizerApplicationRepository;
import com.mayank.Event.repository.UserRepository;
import com.mayank.Event.services.KeycloakRoleService;
import com.mayank.Event.services.OrganizerApplicationService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizerApplicationServiceImpl implements OrganizerApplicationService {
	private final OrganizerApplicationRepository applicationRepository;
	private final UserRepository userRepository;
	private final KeycloakRoleService keycloakRoleService;

	@Override
	@Transactional
	public OrganizerApplication submit(UUID userId, String organizationName, String contactNumber, String description) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not provisioned"));

		if (!user.getRoles().contains(ApplicationRoleEnum.CUSTOMER)
				|| user.getRoles().stream().anyMatch(role -> role == ApplicationRoleEnum.ORGANIZER
						|| role == ApplicationRoleEnum.STAFF || role == ApplicationRoleEnum.ADMIN)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only CUSTOMER users may apply to become organizers");
		}
		if (applicationRepository.existsByUser_IdAndStatus(userId, OrganizerApplicationStatus.PENDING)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A pending organizer application already exists");
		}

		OrganizerApplication application = OrganizerApplication.builder()
				.user(user)
				.organizationName(organizationName.trim())
				.contactNumber(contactNumber.trim())
				.description(description.trim())
				.status(OrganizerApplicationStatus.PENDING)
				.build();
		return applicationRepository.save(application);
	}

	@Override
	@Transactional(readOnly = true)
	public OrganizerApplication getMyApplication(UUID userId) {
		return applicationRepository.findTopByUser_IdOrderByCreatedAtDesc(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No organizer application found"));
	}

	@Override
	@Transactional(readOnly = true)
	public Page<OrganizerApplication> list(OrganizerApplicationStatus status, Pageable pageable) {
		return status == null
				? applicationRepository.findAll(pageable)
				: applicationRepository.findByStatus(status, pageable);
	}

	@Override
	@Transactional
	public OrganizerApplication approve(UUID applicationId, UUID adminUserId) {
		OrganizerApplication application = applicationRepository.findById(applicationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer application not found"));
		if (application.getUser().getId().equals(adminUserId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrators cannot approve their own application");
		}
		if (application.getStatus() == OrganizerApplicationStatus.APPROVED) {
			keycloakRoleService.assignRealmRole(application.getUser().getId(), "ORGANIZER");
			return application;
		}
		if (application.getStatus() != OrganizerApplicationStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending applications can be approved");
		}

		User applicant = application.getUser();
		boolean organizerAssigned = false;
		try {
			keycloakRoleService.assignRealmRole(applicant.getId(), "ORGANIZER");
			organizerAssigned = true;
			applicant.getRoles().add(ApplicationRoleEnum.ORGANIZER);
			userRepository.save(applicant);
			application.setStatus(OrganizerApplicationStatus.APPROVED);
			application.setRejectionReason(null);
			return applicationRepository.save(application);
		} catch (KeycloakRoleException exception) {
			applicant.getRoles().remove(ApplicationRoleEnum.ORGANIZER);
			application.setStatus(OrganizerApplicationStatus.PENDING);
			if (organizerAssigned) {
				try {
					keycloakRoleService.removeRealmRole(applicant.getId(), "ORGANIZER");
				} catch (RuntimeException compensationException) {
					throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
							"Approval partially failed and Keycloak compensation did not complete: " + compensationException.getMessage());
				}
			}
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Unable to synchronize ORGANIZER role with Keycloak");
		} catch (RuntimeException exception) {
			applicant.getRoles().remove(ApplicationRoleEnum.ORGANIZER);
			application.setStatus(OrganizerApplicationStatus.PENDING);
			if (organizerAssigned) {
				try {
					keycloakRoleService.removeRealmRole(applicant.getId(), "ORGANIZER");
				} catch (RuntimeException compensationException) {
					throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
							"Approval partially failed and Keycloak compensation did not complete: " + compensationException.getMessage());
				}
			}
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Unable to synchronize ORGANIZER role with Keycloak");
		}
	}

	@Override
	@Transactional
	public OrganizerApplication reject(UUID applicationId, UUID adminUserId, String reason) {
		OrganizerApplication application = applicationRepository.findById(applicationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer application not found"));
		if (application.getStatus() == OrganizerApplicationStatus.REJECTED) {
			return application;
		}
		if (application.getStatus() != OrganizerApplicationStatus.PENDING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending applications can be rejected");
		}
		if (application.getUser().getId().equals(adminUserId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrators cannot reject their own application");
		}

		application.setStatus(OrganizerApplicationStatus.REJECTED);
		application.setRejectionReason(reason == null ? null : reason.trim());
		return applicationRepository.save(application);
	}
}
