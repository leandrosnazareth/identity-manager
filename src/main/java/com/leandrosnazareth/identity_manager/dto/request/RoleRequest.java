package com.leandrosnazareth.identity_manager.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleRequest {

	@NotBlank
	@Size(max = 100)
	private String name;

	@Size(max = 255)
	private String description;

	private Set<Long> permissionIds;
}
