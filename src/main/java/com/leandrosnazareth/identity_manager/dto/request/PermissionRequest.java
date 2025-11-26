package com.leandrosnazareth.identity_manager.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PermissionRequest {
	@NotBlank
	@Size(max = 100)
	private String name;

	@Size(max = 255)
	private String description;
}
