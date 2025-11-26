package com.leandrosnazareth.identity_manager.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.leandrosnazareth.identity_manager.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

	boolean existsByNameIgnoreCase(String name);

	Optional<Role> findByNameIgnoreCase(String name);

	Page<Role> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
