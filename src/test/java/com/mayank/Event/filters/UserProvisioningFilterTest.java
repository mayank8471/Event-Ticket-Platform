package com.mayank.Event.filters;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.mayank.Event.config.KeycloakJwtAuthenticationConverter;
import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.UserRepository;

import jakarta.servlet.FilterChain;

class UserProvisioningFilterTest {

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void newUserReceivesCustomerRoleByDefault() throws Exception {
		UUID userId = UUID.randomUUID();
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "RS256")
				.subject(userId.toString())
				.issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(300))
				.claim("preferred_username", "customer")
				.claim("email", "customer@example.com")
				.claim("realm_access", Map.of("roles", List.of("default-roles-event-ticket-app")))
				.build();

		JwtAuthenticationToken authentication = (JwtAuthenticationToken) new KeycloakJwtAuthenticationConverter().convert(jwt);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		UserRepository repository = mock(UserRepository.class);
		when(repository.findById(userId)).thenReturn(Optional.empty());
		FilterChain chain = mock(FilterChain.class);

		new UserProvisioningFilter(repository).doFilter(
				new MockHttpServletRequest(), new MockHttpServletResponse(), chain);

		org.mockito.ArgumentCaptor<User> captor = org.mockito.ArgumentCaptor.forClass(User.class);
		verify(repository).save(captor.capture());
		assertTrue(captor.getValue().getRoles().contains(ApplicationRoleEnum.CUSTOMER));
	}
}
