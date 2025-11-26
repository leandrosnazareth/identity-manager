package com.leandrosnazareth.identity_manager.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.leandrosnazareth.identity_manager.security.model.UserPrincipal;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

	private final JwtProperties properties;

	public String generateAccessToken(UserPrincipal principal) {
		return buildToken(principal, properties.getExpiration());
	}

	public String generateRefreshToken(UserPrincipal principal) {
		return buildToken(principal, properties.getRefreshExpiration());
	}

	public Authentication getAuthentication(String token, UserDetails userDetails) {
		return new UsernamePasswordAuthenticationToken(userDetails, token, userDetails.getAuthorities());
	}

	public boolean validateToken(String token) {
		return parseClaims(token) != null;
	}

	public String getUsername(String token) {
		Claims claims = parseClaims(token);
		return claims != null ? claims.getSubject() : null;
	}

	public Instant getExpiry(String token) {
		Claims claims = parseClaims(token);
		if (claims == null || claims.getExpiration() == null) {
			return null;
		}
		return claims.getExpiration().toInstant();
	}

	private String buildToken(UserPrincipal principal, long expirationMs) {
		Instant now = Instant.now();
		Instant expiry = now.plusMillis(expirationMs);
		List<String> roles = principal.getRoles();
		List<String> permissions = principal.getPermissions();

		return Jwts.builder()
			.setSubject(principal.getUsername())
			.setIssuer(properties.getIssuer())
			.setIssuedAt(Date.from(now))
			.setExpiration(Date.from(expiry))
			.claim("roles", roles)
			.claim("permissions", permissions)
			.claim("level", principal.getLevel())
			.signWith(Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8)),
				SignatureAlgorithm.HS256)
			.compact();
	}

	private Claims parseClaims(String token) {
		try {
			Jws<Claims> parsed = Jwts.parserBuilder()
				.setSigningKey(Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8)))
				.build()
				.parseClaimsJws(token);
			return parsed.getBody();
		} catch (Exception ex) {
			return null;
		}
	}

	public List<String> getPermissions(String token) {
		Claims claims = parseClaims(token);
		if (claims == null) {
			return List.of();
		}
		return ((List<?>) claims.getOrDefault("permissions", List.of()))
			.stream()
			.map(Object::toString)
			.collect(Collectors.toList());
	}
}
