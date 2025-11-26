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

import com.leandrosnazareth.identity_manager.dto.request.RoleRequest;
import com.leandrosnazareth.identity_manager.dto.response.RoleResponse;
import com.leandrosnazareth.identity_manager.service.RoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Validated
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

	private final RoleService service;

	@PreAuthorize("hasAuthority('ROLE_READ') or hasRole('ADMIN')")
	@GetMapping
	public Page<RoleResponse> list(@RequestParam(required = false) String search, @PageableDefault Pageable pageable) {
		return service.list(search, pageable);
	}

	@PreAuthorize("hasAuthority('ROLE_READ') or hasRole('ADMIN')")
	@GetMapping("/{id}")
	public RoleResponse findById(@PathVariable Long id) {
		return service.findById(id);
	}

	@PreAuthorize("(hasAuthority('ROLE_CREATE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 1)")
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RoleResponse create(@Valid @RequestBody RoleRequest request) {
		return service.create(request);
	}

	@PreAuthorize("(hasAuthority('ROLE_UPDATE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 1)")
	@PutMapping("/{id}")
	public RoleResponse update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
		return service.update(id, request);
	}

	@PreAuthorize("(hasAuthority('ROLE_DELETE') or hasRole('ADMIN')) and @hierarchySecurity.hasLevel(authentication, 1)")
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}
}
