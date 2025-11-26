package com.leandrosnazareth.identity_manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class IdentityManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityManagerApplication.class, args);
	}

}
