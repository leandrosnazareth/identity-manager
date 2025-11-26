package com.leandrosnazareth.identity_manager.security.model;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.leandrosnazareth.identity_manager.entity.Permission;
import com.leandrosnazareth.identity_manager.entity.Role;
import com.leandrosnazareth.identity_manager.entity.SystemUser;

import lombok.Getter;

@Getter
public class UserPrincipal implements UserDetails {
	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String username;
	private final String password;
	private final boolean enabled;
	private final boolean locked;
	private final Integer level;
	private final Set<Role> roles;

	public UserPrincipal(SystemUser user) {
		this.id = user.getId();
		this.username = user.getUsername();
		this.password = user.getPassword();
		this.enabled = user.isEnabled();
		this.locked = user.isLocked();
		this.level = user.getLevel();
		this.roles = user.getRoles();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		Set<String> authorities = roles.stream()
			.map(Role::getName)
			.collect(Collectors.toSet());

		authorities.addAll(roles.stream()
			.flatMap(role -> role.getPermissions().stream())
			.map(Permission::getName)
			.collect(Collectors.toSet()));

		return authorities.stream()
			.map(SimpleGrantedAuthority::new)
			.collect(Collectors.toSet());
	}

	public List<String> getPermissions() {
		return roles.stream()
			.flatMap(role -> role.getPermissions().stream())
			.map(Permission::getName)
			.distinct()
			.toList();
	}

	public List<String> getRoles() {
		return roles.stream()
			.map(Role::getName)
			.toList();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return !locked;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}
}
