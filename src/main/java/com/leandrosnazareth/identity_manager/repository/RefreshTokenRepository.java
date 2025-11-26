package com.leandrosnazareth.identity_manager.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.leandrosnazareth.identity_manager.entity.RefreshToken;
import com.leandrosnazareth.identity_manager.entity.SystemUser;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	Optional<RefreshToken> findByToken(String token);

	void deleteByUser(SystemUser user);

	long deleteByExpiresAtBefore(Instant now);
}
