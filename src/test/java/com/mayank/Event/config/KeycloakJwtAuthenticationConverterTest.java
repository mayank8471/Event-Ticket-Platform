package com.mayank.Event.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakJwtAuthenticationConverterTest {

	@Test
	void mapsRealmRolesToRoleAuthorities() {
		Jwt jwt = Jwt.withTokenValue("token")
				.header("alg", "RS256")
				.subject("11111111-1111-1111-1111-111111111111")
				.issuedAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(300))
				.claim("realm_access", Map.of("roles", List.of("CUSTOMER", "ROLE_ORGANIZER", "offline_access")))
				.build();

		AbstractAuthenticationToken authentication = new KeycloakJwtAuthenticationConverter().convert(jwt);

		assertTrue(authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER")));
		assertTrue(authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ORGANIZER")));
		assertTrue(authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_OFFLINE_ACCESS")));
	}
}
