package com.leandrosnazareth.identity_manager.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.leandrosnazareth.identity_manager.repository.SystemUserRepository;
import com.leandrosnazareth.identity_manager.security.model.UserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final SystemUserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByUsernameIgnoreCase(username)
			.map(UserPrincipal::new)
			.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));
	}
}
