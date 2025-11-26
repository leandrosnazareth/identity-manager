package com.leandrosnazareth.identity_manager.dto.response;

import java.time.Instant;

import lombok.Data;

@Data
public class PermissionResponse {
	private Long id;
	private String name;
	private String description;
	private Instant createdAt;
	private Instant updatedAt;
}
