package com.leandrosnazareth.identity_manager.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.identity_manager.entity.RefreshToken;
import com.leandrosnazareth.identity_manager.entity.SystemUser;
import com.leandrosnazareth.identity_manager.exception.InvalidTokenException;
import com.leandrosnazareth.identity_manager.repository.RefreshTokenRepository;
import com.leandrosnazareth.identity_manager.security.JwtProperties;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository repository;
	private final JwtProperties properties;

	@Transactional
	public RefreshToken create(SystemUser user) {
		repository.deleteByUser(user);
		RefreshToken refreshToken = RefreshToken.builder()
			.token(UUID.randomUUID() + ":" + UUID.randomUUID())
			.expiresAt(Instant.now().plusMillis(properties.getRefreshExpiration()))
			.user(user)
			.build();
		return repository.save(refreshToken);
	}

	@Transactional(readOnly = true)
	public RefreshToken validate(String token) {
		RefreshToken refreshToken = repository.findByToken(token)
			.orElseThrow(() -> new InvalidTokenException("Refresh token inválido"));
		if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
			repository.delete(refreshToken);
			throw new InvalidTokenException("Refresh token expirado");
		}
		return refreshToken;
	}

	@Transactional
	public long purgeExpired() {
		return repository.deleteByExpiresAtBefore(Instant.now());
	}
}
