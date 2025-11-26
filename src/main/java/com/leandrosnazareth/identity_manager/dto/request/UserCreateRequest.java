package com.leandrosnazareth.identity_manager.dto.request;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequest {

	@NotBlank
	@Size(max = 120)
	private String username;

	@NotBlank
	@Email
	@Size(max = 180)
	private String email;

	@Size(max = 120)
	private String firstName;

	@Size(max = 120)
	private String lastName;

	@NotBlank
	@Size(min = 8, max = 255)
	private String password;

	@NotNull
	@Min(0)
	private Integer level;

	private boolean enabled = true;

	private boolean locked = false;

	private Set<Long> roleIds;
}
