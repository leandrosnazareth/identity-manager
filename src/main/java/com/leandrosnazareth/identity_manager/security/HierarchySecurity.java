package com.leandrosnazareth.identity_manager.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.leandrosnazareth.identity_manager.security.model.UserPrincipal;

@Component("hierarchySecurity")
public class HierarchySecurity {

	public boolean hasLevel(Authentication authentication, int requiredLevel) {
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}
		Object principal = authentication.getPrincipal();
		if (principal instanceof UserPrincipal userPrincipal) {
			return userPrincipal.getLevel() != null && userPrincipal.getLevel() <= requiredLevel;
		}
		return false;
	}
}
