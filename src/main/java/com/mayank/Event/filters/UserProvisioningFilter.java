package com.mayank.Event.filters;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mayank.Event.config.KeycloakJwtAuthenticationConverter;
import com.mayank.Event.domain.ApplicationRoleEnum;
import com.mayank.Event.entities.User;
import com.mayank.Event.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserProvisioningFilter extends OncePerRequestFilter {

	private final UserRepository userRepo;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		@Nullable
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.isAuthenticated()
				&& authentication.getPrincipal() instanceof Jwt jwt) {

			UUID keyCloakId = UUID.fromString(jwt.getSubject());
			User user = userRepo.findById(keyCloakId).orElseGet(() -> {
				User provisioned = new User();
				provisioned.setId(keyCloakId);
				return provisioned;
			});

			String username = jwt.getClaimAsString("preferred_username");
			if (username == null || username.isBlank()) {
				username = jwt.getClaimAsString("name");
			}
			if (username == null || username.isBlank()) {
				username = jwt.getSubject();
			}

			String email = jwt.getClaimAsString("email");
			if (email == null || email.isBlank()) {
				email = username;
			}

			user.setName(username);
			user.setEmail(email);

			Set<ApplicationRoleEnum> synchronizedRoles = new HashSet<>();
			synchronizedRoles.add(ApplicationRoleEnum.CUSTOMER);
			for (String role : KeycloakJwtAuthenticationConverter.extractRealmRoles(jwt)) {
				try {
					synchronizedRoles.add(ApplicationRoleEnum.valueOf(role));
				} catch (IllegalArgumentException ignored) {
					// Ignore realm roles that are unrelated to application authorization.
				}
			}
			user.setRoles(synchronizedRoles);
			userRepo.save(user);

		}
		
		filterChain.doFilter(request, response);
	}

}
