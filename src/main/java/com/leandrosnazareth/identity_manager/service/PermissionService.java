package com.leandrosnazareth.identity_manager.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.identity_manager.dto.request.PermissionRequest;
import com.leandrosnazareth.identity_manager.dto.response.PermissionResponse;
import com.leandrosnazareth.identity_manager.entity.Permission;
import com.leandrosnazareth.identity_manager.exception.BusinessException;
import com.leandrosnazareth.identity_manager.exception.ResourceNotFoundException;
import com.leandrosnazareth.identity_manager.mapper.PermissionMapper;
import com.leandrosnazareth.identity_manager.repository.PermissionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PermissionService {

	private final PermissionRepository repository;
	private final PermissionMapper mapper;

	@Transactional
	public PermissionResponse create(PermissionRequest request) {
		if (repository.existsByNameIgnoreCase(request.getName())) {
			throw new BusinessException("Permissão já cadastrada: " + request.getName());
		}
		Permission permission = Permission.builder()
			.name(request.getName().trim())
			.description(request.getDescription())
			.build();
		return mapper.toResponse(repository.save(permission));
	}

	@Transactional
	public PermissionResponse update(Long id, PermissionRequest request) {
		Permission permission = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Permissão não encontrada"));
		if (!permission.getName().equalsIgnoreCase(request.getName())
			&& repository.existsByNameIgnoreCase(request.getName())) {
			throw new BusinessException("Permissão já cadastrada: " + request.getName());
		}
		permission.setName(request.getName().trim());
		permission.setDescription(request.getDescription());
		return mapper.toResponse(repository.save(permission));
	}

	@Transactional(readOnly = true)
	public PermissionResponse findById(Long id) {
		return repository.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("Permissão não encontrada"));
	}

	@Transactional
	public void delete(Long id) {
		if (!repository.existsById(id)) {
			throw new ResourceNotFoundException("Permissão não encontrada");
		}
		repository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public Page<PermissionResponse> list(String search, Pageable pageable) {
		if (search != null && !search.isBlank()) {
			return repository.findByNameContainingIgnoreCase(search, pageable)
				.map(mapper::toResponse);
		}
		return repository.findAll(pageable).map(mapper::toResponse);
	}
}
