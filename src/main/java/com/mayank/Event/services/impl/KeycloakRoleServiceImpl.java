package com.mayank.Event.services.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.mayank.Event.exceptions.KeycloakRoleException;
import com.mayank.Event.services.KeycloakRoleService;

@Service
public class KeycloakRoleServiceImpl implements KeycloakRoleService {
	private final RestClient restClient;
	private final String serverUrl;
	private final String realm;
	private final String clientId;
	private final String clientSecret;

	public KeycloakRoleServiceImpl(
			@Value("${keycloak.admin.server-url:${KEYCLOAK_ADMIN_SERVER_URL:http://localhost:9090}}") String serverUrl,
			@Value("${keycloak.admin.realm:${KEYCLOAK_ADMIN_REALM:event-ticket-app}}") String realm,
			@Value("${keycloak.admin.client-id:${KEYCLOAK_ADMIN_CLIENT_ID:}}") String clientId,
			@Value("${keycloak.admin.client-secret:${KEYCLOAK_ADMIN_CLIENT_SECRET:}}") String clientSecret) {
		this.restClient = RestClient.builder().build();
		this.serverUrl = serverUrl.replaceAll("/$", "");
		this.realm = realm;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
	}

	@Override
	public void assignRealmRole(UUID userId, String roleName) {
		changeRealmRole(userId, roleName, false);
	}

	@Override
	public void removeRealmRole(UUID userId, String roleName) {
		changeRealmRole(userId, roleName, true);
	}

	private void changeRealmRole(UUID userId, String roleName, boolean remove) {
		if (clientId.isBlank() || clientSecret.isBlank()) {
			throw new KeycloakRoleException("Keycloak admin credentials are not configured", null);
		}
		try {
			String accessToken = getAdminAccessToken();
			RoleRepresentation role = restClient.get()
					.uri(serverUrl + "/admin/realms/{realm}/roles/{roleName}", realm, roleName)
					.header("Authorization", "Bearer " + accessToken)
					.retrieve()
					.body(RoleRepresentation.class);
			if (role == null) {
				throw new KeycloakRoleException("Keycloak role not found: " + roleName, null);
			}

			String path = "/admin/realms/{realm}/users/{userId}/role-mappings/realm";
			if (remove) {
				restClient.method(HttpMethod.DELETE)
						.uri(serverUrl + path, realm, userId)
						.header("Authorization", "Bearer " + accessToken)
						.header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
						.body(List.of(role))
						.retrieve()
						.toBodilessEntity();
			} else {
				restClient.post()
						.uri(serverUrl + path, realm, userId)
						.header("Authorization", "Bearer " + accessToken)
						.header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
						.body(List.of(role))
						.retrieve()
						.toBodilessEntity();
			}
		} catch (KeycloakRoleException exception) {
			throw exception;
		} catch (RestClientException exception) {
			throw new KeycloakRoleException("Unable to synchronize role " + roleName + " with Keycloak", exception);
		}
	}

	private String getAdminAccessToken() {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "client_credentials");
		form.add("client_id", clientId);
		form.add("client_secret", clientSecret);

		TokenResponse response = restClient.post()
				.uri(serverUrl + "/realms/{realm}/protocol/openid-connect/token", realm)
				.header("Content-Type", MediaType.APPLICATION_FORM_URLENCODED_VALUE)
				.body(form)
				.retrieve()
				.body(TokenResponse.class);
		if (response == null || response.accessToken() == null) {
			throw new KeycloakRoleException("Keycloak admin authentication failed", null);
		}
		return response.accessToken();
	}

	private record TokenResponse(String access_token) {
		String accessToken() {
			return access_token;
		}
	}

	private record RoleRepresentation(String id, String name) {
	}
}
