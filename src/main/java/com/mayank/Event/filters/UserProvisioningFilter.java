package com.mayank.Event.filters;

import java.io.IOException;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mayank.Event.Entity.User;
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

			if (!userRepo.existsById(keyCloakId)) {
				User user = new User();
				user.setId(keyCloakId);
				user.setName(jwt.getClaimAsString("preferred_username"));
				user.setEmail(jwt.getClaimAsString("email"));

				userRepo.save(user);

			}

		}
		
		filterChain.doFilter(request, response);
	}

}
