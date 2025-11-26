package com.leandrosnazareth.identity_manager.config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.leandrosnazareth.identity_manager.entity.Permission;
import com.leandrosnazareth.identity_manager.entity.Role;
import com.leandrosnazareth.identity_manager.entity.SystemUser;
import com.leandrosnazareth.identity_manager.repository.PermissionRepository;
import com.leandrosnazareth.identity_manager.repository.RoleRepository;
import com.leandrosnazareth.identity_manager.repository.SystemUserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

	private final PermissionRepository permissionRepository;
	private final RoleRepository roleRepository;
	private final SystemUserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Bean
	CommandLineRunner seedData() {
		return args -> {
			List<String> defaultPermissions = Arrays.asList(
				"USER_CREATE", "USER_READ", "USER_UPDATE", "USER_DELETE",
				"ROLE_CREATE", "ROLE_READ", "ROLE_UPDATE", "ROLE_DELETE",
				"PERMISSION_CREATE", "PERMISSION_READ", "PERMISSION_UPDATE", "PERMISSION_DELETE"
			);

			Set<Permission> permissions = defaultPermissions.stream()
				.map(name -> permissionRepository.findByNameIgnoreCase(name)
					.orElseGet(() -> permissionRepository.save(Permission.builder()
						.name(name)
						.description(name.replace("_", " ").toLowerCase())
						.build())))
				.collect(Collectors.toSet());

			Role adminRole = roleRepository.findByNameIgnoreCase("ROLE_ADMIN")
				.orElseGet(() -> roleRepository.save(Role.builder()
					.name("ROLE_ADMIN")
					.description("Administrador do sistema")
					.permissions(new HashSet<>(permissions))
					.build()));

			Role managerRole = roleRepository.findByNameIgnoreCase("ROLE_MANAGER")
				.orElseGet(() -> roleRepository.save(Role.builder()
					.name("ROLE_MANAGER")
					.description("Gerente")
					.permissions(permissions.stream()
						.filter(p -> !p.getName().startsWith("PERMISSION_"))
						.collect(Collectors.toSet()))
					.build()));

			Role userRole = roleRepository.findByNameIgnoreCase("ROLE_USER")
				.orElseGet(() -> roleRepository.save(Role.builder()
					.name("ROLE_USER")
					.description("Usuário padrão")
					.permissions(permissions.stream()
						.filter(p -> p.getName().equals("USER_READ"))
						.collect(Collectors.toSet()))
					.build()));

			if (userRepository.count() == 0) {
				SystemUser admin = SystemUser.builder()
					.username("admin")
					.email("admin@local")
					.password(passwordEncoder.encode("Admin@123"))
					.enabled(true)
					.locked(false)
					.level(1)
					.roles(Set.of(adminRole))
					.firstName("Admin")
					.lastName("User")
					.build();
				userRepository.save(admin);
				log.info("Usuário admin criado (admin/Admin@123)");
			} else {
				log.info("Usuários já existentes, seed ignorado.");
			}
		};
	}
}
