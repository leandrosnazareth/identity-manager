package com.leandrosnazareth.identity_manager.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.leandrosnazareth.identity_manager.entity.SystemUser;

public interface SystemUserRepository extends JpaRepository<SystemUser, Long> {

	Optional<SystemUser> findByUsernameIgnoreCase(String username);

	Optional<SystemUser> findByEmailIgnoreCase(String email);

	boolean existsByUsernameIgnoreCase(String username);

	boolean existsByEmailIgnoreCase(String email);

	@Query("select u from SystemUser u where lower(u.username) like lower(concat('%', :term, '%')) "
		+ "or lower(u.email) like lower(concat('%', :term, '%'))")
	Page<SystemUser> search(@Param("term") String term, Pageable pageable);
}
