package com.leandrosnazareth.identity_manager.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.leandrosnazareth.identity_manager.entity.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
	boolean existsByNameIgnoreCase(String name);

	java.util.Optional<Permission> findByNameIgnoreCase(String name);

	Page<Permission> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
