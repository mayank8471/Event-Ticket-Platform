package com.mayank.Event.services;

import java.util.UUID;

public interface KeycloakRoleService {
	void assignRealmRole(UUID userId, String roleName);
	void removeRealmRole(UUID userId, String roleName);
}
