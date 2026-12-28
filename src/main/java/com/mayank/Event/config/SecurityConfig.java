package com.mayank.Event.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;

import com.mayank.Event.filters.UserProvisioningFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(
			HttpSecurity http,
			UserProvisioningFilter userProvisioningFilter,
			KeycloakJwtAuthenticationConverter jwtAuthenticationConverter)
					throws Exception{
		http 
		.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.GET, "/api/v1/published-events", "/api/v1/published-events/**").permitAll()
				.requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
				.requestMatchers(HttpMethod.POST, "/api/v1/events").hasRole("ORGANIZER")
				.requestMatchers(HttpMethod.PUT, "/api/v1/events/{eventId}").hasRole("ORGANIZER")
				.requestMatchers(HttpMethod.DELETE, "/api/v1/events/{eventId}").hasRole("ORGANIZER")
				.requestMatchers(HttpMethod.GET, "/api/v1/events", "/api/v1/events/analytics", "/api/v1/events/{eventId}").hasRole("ORGANIZER")
				.requestMatchers("/api/v1/ticket-validations/**").hasAnyRole("ORGANIZER", "STAFF")
				.requestMatchers("/api/v1/events/*/staff/invitations", "/api/v1/events/*/staff", "/api/v1/events/*/staff/*", "/api/v1/staff/invitations/*")
					.authenticated()
				.anyRequest().authenticated())
		
		.csrf(csrf -> csrf.disable())
		
		.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		
		.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
				
		.addFilterAfter(userProvisioningFilter,BearerTokenAuthenticationFilter.class);
		
         return http.build();
	}

}
