package com.leandrosnazareth.identity_manager.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.security.SecuritySchemes;
import io.swagger.v3.oas.annotations.servers.Server;

@Configuration
@OpenAPIDefinition(
	info = @Info(title = "Identity Manager API", version = "1.0", description = "Cadastro de usuários, perfis e permissões"),
	servers = @Server(url = "/"),
	security = @SecurityRequirement(name = "bearer-jwt")
)
@SecuritySchemes({
	@SecurityScheme(
		name = "bearer-jwt",
		type = io.swagger.v3.oas.annotations.enums.SecuritySchemeType.HTTP,
		scheme = "bearer",
		bearerFormat = "JWT",
		description = "Insira o token gerado em /api/auth/login"
	)
})
public class OpenApiConfig {
}
