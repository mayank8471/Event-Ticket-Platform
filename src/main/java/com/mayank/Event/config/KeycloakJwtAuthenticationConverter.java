package com.mayank.Event.config;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		Set<GrantedAuthority> authorities = new LinkedHashSet<>();
		for (String role : extractRealmRoles(jwt)) {
			authorities.add(new SimpleGrantedAuthority(toAuthority(role)));
		}
		return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
	}

	public static Set<String> extractRealmRoles(Jwt jwt) {
		Object realmAccess = jwt.getClaim("realm_access");
		if (!(realmAccess instanceof Map<?, ?> realmAccessMap)) {
			return Collections.emptySet();
		}

		Object roles = realmAccessMap.get("roles");
		if (!(roles instanceof Collection<?> roleValues)) {
			return Collections.emptySet();
		}

		Set<String> normalized = new LinkedHashSet<>();
		for (Object role : roleValues) {
			if (role instanceof String value && !value.isBlank()) {
				String upper = value.trim().toUpperCase();
				normalized.add(upper.startsWith("ROLE_") ? upper.substring(5) : upper);
			}
		}
		return normalized;
	}

	private static String toAuthority(String role) {
		return role.startsWith("ROLE_") ? role : "ROLE_" + role;
	}
}
