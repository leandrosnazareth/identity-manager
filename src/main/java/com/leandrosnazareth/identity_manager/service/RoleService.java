package com.leandrosnazareth.identity_manager.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.identity_manager.dto.request.RoleRequest;
import com.leandrosnazareth.identity_manager.dto.response.RoleResponse;
import com.leandrosnazareth.identity_manager.entity.Permission;
import com.leandrosnazareth.identity_manager.entity.Role;
import com.leandrosnazareth.identity_manager.exception.BusinessException;
import com.leandrosnazareth.identity_manager.exception.ResourceNotFoundException;
import com.leandrosnazareth.identity_manager.mapper.RoleMapper;
import com.leandrosnazareth.identity_manager.repository.PermissionRepository;
import com.leandrosnazareth.identity_manager.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoleService {

	private final RoleRepository repository;
	private final PermissionRepository permissionRepository;
	private final RoleMapper mapper;

	@Transactional
	public RoleResponse create(RoleRequest request) {
		if (repository.existsByNameIgnoreCase(request.getName())) {
			throw new BusinessException("Perfil já cadastrado: " + request.getName());
		}
		Role role = Role.builder()
			.name(request.getName().trim())
			.description(request.getDescription())
			.permissions(resolvePermissions(request.getPermissionIds()))
			.build();
		return mapper.toResponse(repository.save(role));
	}

	@Transactional
	public RoleResponse update(Long id, RoleRequest request) {
		Role role = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado"));
		if (!role.getName().equalsIgnoreCase(request.getName()) && repository.existsByNameIgnoreCase(request.getName())) {
			throw new BusinessException("Perfil já cadastrado: " + request.getName());
		}
		role.setName(request.getName().trim());
		role.setDescription(request.getDescription());
		role.setPermissions(resolvePermissions(request.getPermissionIds()));
		return mapper.toResponse(repository.save(role));
	}

	@Transactional(readOnly = true)
	public RoleResponse findById(Long id) {
		return repository.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("Perfil não encontrado"));
	}

	@Transactional
	public void delete(Long id) {
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Perfil não encontrado");
		}
		repository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public Page<RoleResponse> list(String search, Pageable pageable) {
		if (search != null && !search.isBlank()) {
			return repository.findByNameContainingIgnoreCase(search, pageable)
				.map(mapper::toResponse);
		}
		return repository.findAll(pageable).map(mapper::toResponse);
	}

	private Set<Permission> resolvePermissions(Set<Long> permissionIds) {
		if (permissionIds == null || permissionIds.isEmpty()) {
			return new HashSet<>();
		}
		Set<Permission> permissions = new HashSet<>(permissionRepository.findAllById(permissionIds));
		if (permissions.size() != permissionIds.size()) {
			throw new BusinessException("Uma ou mais permissões não foram encontradas.");
		}
		return permissions;
	}
}
