package com.leandrosnazareth.identity_manager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.leandrosnazareth.identity_manager.dto.request.AuthenticationRequest;
import com.leandrosnazareth.identity_manager.dto.request.RefreshTokenRequest;
import com.leandrosnazareth.identity_manager.dto.response.AuthResponse;
import com.leandrosnazareth.identity_manager.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/login")
	@ResponseStatus(HttpStatus.OK)
	public AuthResponse login(@Valid @RequestBody AuthenticationRequest request) {
		return authService.authenticate(request);
	}

	@PostMapping("/refresh")
	public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return authService.refresh(request);
	}
}
