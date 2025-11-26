package com.leandrosnazareth.identity_manager.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
	private String accessToken;
	private String refreshToken;
	private String tokenType;
	private Instant expiresAt;
}
