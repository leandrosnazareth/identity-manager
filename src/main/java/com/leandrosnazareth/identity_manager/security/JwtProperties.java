package com.leandrosnazareth.identity_manager.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {
	private String secret;
	private long expiration; // milliseconds
	private long refreshExpiration; // milliseconds
	private String issuer = "identity-manager";
}
