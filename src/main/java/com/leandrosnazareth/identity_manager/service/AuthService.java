package com.leandrosnazareth.identity_manager.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.identity_manager.dto.request.AuthenticationRequest;
import com.leandrosnazareth.identity_manager.dto.request.RefreshTokenRequest;
import com.leandrosnazareth.identity_manager.dto.response.AuthResponse;
import com.leandrosnazareth.identity_manager.dto.response.TokenResponse;
import com.leandrosnazareth.identity_manager.dto.response.UserResponse;
import com.leandrosnazareth.identity_manager.entity.RefreshToken;
import com.leandrosnazareth.identity_manager.entity.SystemUser;
import com.leandrosnazareth.identity_manager.mapper.UserMapper;
import com.leandrosnazareth.identity_manager.security.JwtTokenProvider;
import com.leandrosnazareth.identity_manager.security.model.UserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final RefreshTokenService refreshTokenService;
	private final JwtTokenProvider tokenProvider;
	private final UserMapper userMapper;

	@Transactional
	public AuthResponse authenticate(AuthenticationRequest request) {
		Authentication authentication = authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

		UserDetails principal = (UserDetails) authentication.getPrincipal();
		SystemUser user = userService.loadEntityByUsername(principal.getUsername());
		UserPrincipal userPrincipal = new UserPrincipal(user);
		String accessToken = tokenProvider.generateAccessToken(userPrincipal);
		RefreshToken refreshToken = refreshTokenService.create(user);
		return buildResponse(user, accessToken, refreshToken.getToken());
	}

	@Transactional
	public AuthResponse refresh(RefreshTokenRequest request) {
		RefreshToken stored = refreshTokenService.validate(request.getRefreshToken());
		SystemUser user = stored.getUser();
		refreshTokenService.purgeExpired();
		UserPrincipal principal = new UserPrincipal(user);
		String accessToken = tokenProvider.generateAccessToken(principal);
		RefreshToken newRefresh = refreshTokenService.create(user);
		return buildResponse(user, accessToken, newRefresh.getToken());
	}

	private AuthResponse buildResponse(SystemUser user, String accessToken, String refreshToken) {
		UserResponse userResponse = userMapper.toResponse(user);
		TokenResponse token = TokenResponse.builder()
			.accessToken(accessToken)
			.refreshToken(refreshToken)
			.tokenType("Bearer")
			.expiresAt(tokenProvider.getExpiry(accessToken))
			.build();
		return AuthResponse.builder()
			.token(token)
			.user(userResponse)
			.build();
	}
}
