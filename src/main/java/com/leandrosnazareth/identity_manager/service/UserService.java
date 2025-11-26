package com.leandrosnazareth.identity_manager.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.identity_manager.dto.request.UserCreateRequest;
import com.leandrosnazareth.identity_manager.dto.request.UserUpdateRequest;
import com.leandrosnazareth.identity_manager.dto.response.UserResponse;
import com.leandrosnazareth.identity_manager.entity.Role;
import com.leandrosnazareth.identity_manager.entity.SystemUser;
import com.leandrosnazareth.identity_manager.exception.BusinessException;
import com.leandrosnazareth.identity_manager.exception.ResourceNotFoundException;
import com.leandrosnazareth.identity_manager.mapper.UserMapper;
import com.leandrosnazareth.identity_manager.repository.RefreshTokenRepository;
import com.leandrosnazareth.identity_manager.repository.RoleRepository;
import com.leandrosnazareth.identity_manager.repository.SystemUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final SystemUserRepository repository;
	private final RoleRepository roleRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final UserMapper mapper;

	@Transactional
	public UserResponse create(UserCreateRequest request) {
		validateUniqueFields(request.getUsername(), request.getEmail(), null);
		SystemUser user = SystemUser.builder()
			.username(request.getUsername().trim())
			.email(request.getEmail().trim())
			.firstName(request.getFirstName())
			.lastName(request.getLastName())
			.password(passwordEncoder.encode(request.getPassword()))
			.level(request.getLevel())
			.enabled(request.isEnabled())
			.locked(request.isLocked())
			.roles(resolveRoles(request.getRoleIds()))
			.build();
		return mapper.toResponse(repository.save(user));
	}

	@Transactional
	public UserResponse update(Long id, UserUpdateRequest request) {
		SystemUser user = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		validateUniqueFields(request.getUsername(), request.getEmail(), id);

		user.setUsername(request.getUsername().trim());
		user.setEmail(request.getEmail().trim());
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setLevel(request.getLevel());
		user.setEnabled(request.isEnabled());
		user.setLocked(request.isLocked());
		if (request.getPassword() != null && !request.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(request.getPassword()));
		}
		user.setRoles(resolveRoles(request.getRoleIds()));
		return mapper.toResponse(repository.save(user));
	}

	@Transactional(readOnly = true)
	public Page<UserResponse> list(String search, Pageable pageable) {
		Pageable safePageable = sanitizePageable(pageable);
		if (search != null && !search.isBlank()) {
			return repository.search(search, safePageable).map(mapper::toResponse);
		}
		return repository.findAll(safePageable).map(mapper::toResponse);
	}

	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		return repository.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
	}

	@Transactional
	public void delete(Long id) {
		SystemUser user = repository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
		refreshTokenRepository.deleteByUser(user);
		repository.delete(user);
	}

	@Transactional(readOnly = true)
	public SystemUser loadEntityByUsername(String username) {
		return repository.findByUsernameIgnoreCase(username)
			.orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
	}

	private void validateUniqueFields(String username, String email, Long id) {
		boolean usernameTaken = repository.findByUsernameIgnoreCase(username)
			.filter(existing -> id == null || !existing.getId().equals(id))
			.isPresent();
		if (usernameTaken) {
			throw new BusinessException("Já existe usuário com este login");
		}
		boolean emailTaken = repository.findByEmailIgnoreCase(email)
			.filter(existing -> id == null || !existing.getId().equals(id))
			.isPresent();
		if (emailTaken) {
			throw new BusinessException("Já existe usuário com este e-mail");
		}
	}

	private Pageable sanitizePageable(Pageable pageable) {
		Set<String> allowed = Set.of("id", "username", "email", "firstName", "lastName", "level", "createdAt", "updatedAt");
		if (!pageable.getSort().isSorted()) {
			return pageable;
		}
		java.util.List<Sort.Order> orders = pageable.getSort().stream()
			.filter(order -> allowed.contains(order.getProperty()))
			.toList();
		if (orders.isEmpty()) {
			return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
		}
		return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
	}

	private Set<Role> resolveRoles(Set<Long> roleIds) {
		if (roleIds == null || roleIds.isEmpty()) {
			return new HashSet<>();
		}
		Set<Role> roles = new HashSet<>(roleRepository.findAllById(roleIds));
		if (roles.size() != roleIds.size()) {
			throw new BusinessException("Um ou mais perfis não foram encontrados.");
		}
		return roles;
	}
}
