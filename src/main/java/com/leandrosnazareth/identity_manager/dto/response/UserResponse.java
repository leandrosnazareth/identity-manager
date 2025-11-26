package com.leandrosnazareth.identity_manager.dto.response;

import java.time.Instant;
import java.util.Set;

import lombok.Data;

@Data
public class UserResponse {
	private Long id;
	private String username;
	private String email;
	private String firstName;
	private String lastName;
	private Integer level;
	private boolean enabled;
	private boolean locked;
	private Set<RoleResponse> roles;
	private Instant createdAt;
	private Instant updatedAt;
}
