package com.leandrosnazareth.identity_manager.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.leandrosnazareth.identity_manager.dto.request.UserCreateRequest;
import com.leandrosnazareth.identity_manager.dto.request.UserUpdateRequest;
import com.leandrosnazareth.identity_manager.dto.response.UserResponse;
import com.leandrosnazareth.identity_manager.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService service;

	@PreAuthorize("hasAuthority('USER_READ') or hasRole('ADMIN')")
	@GetMapping
	public Page<UserResponse> list(@RequestParam(required = false) String search, @PageableDefault Pageable pageable) {
		return service.list(search, pageable);
	}

	@PreAuthorize("hasAuthority('USER_READ') or hasRole('ADMIN')")
	@GetMapping("/{id}")
	public UserResponse findById(@PathVariable Long id) {
		return service.findById(id);
	}

	@PreAuthorize("(hasAuthority('USER_CREATE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 2)")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse create(@Valid @RequestBody UserCreateRequest request) {
		return service.create(request);
	}

	@PreAuthorize("(hasAuthority('USER_UPDATE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 2)")
	@PutMapping("/{id}")
	public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
		return service.update(id, request);
	}

	@PreAuthorize("(hasAuthority('USER_DELETE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 2)")
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}
}
