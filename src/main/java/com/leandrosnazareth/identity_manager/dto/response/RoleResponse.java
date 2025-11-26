package com.leandrosnazareth.identity_manager.dto.response;

import java.time.Instant;
import java.util.Set;

import lombok.Data;

@Data
public class RoleResponse {
	private Long id;
	private String name;
	private String description;
	private Set<PermissionResponse> permissions;
	private Instant createdAt;
	private Instant updatedAt;
}
