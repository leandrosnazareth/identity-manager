## Identity Manager (Spring Boot 3 / Java 17)

API REST para gerenciamento de usuários, perfis (roles) e permissões com autenticação JWT, segurança por nível hierárquico e auditoria.

### Stack
- Spring Boot 3.3, Java 17, Spring Security, Spring Data JPA, Validation
- H2 em memória (dev/test), MapStruct para DTOs, Lombok, Springdoc OpenAPI (Swagger UI)
- JWT (access + refresh token), auditoria com Spring Data

### Executar
```bash
./mvnw spring-boot:run
```
Aplicação: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`  
H2 Console (dev): `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:identitydb`)

Credenciais seed (DataInitializer):
- usuário: `admin`
- senha: `Admin@123`

### Testes
```bash
./mvnw test
```

### JWT & Segurança
- Configurações em `application.yml` (`security.jwt.secret`, expirações de access/refresh).
- Endpoints públicos: `/api/auth/**`, `/v3/api-docs/**`, `/swagger-ui/**`, `/h2-console/**` (apenas dev).
- Autorização combina roles/permissões e nível hierárquico (`hierarchySecurity.hasLevel`): operações de gerenciamento exigem níveis baixos (0/1/2).

### Estrutura de pacotes
- `controller` – REST controllers
- `service` – regras de negócio e transações
- `repository` – Spring Data JPA
- `entity` – entidades com auditoria
- `security` / `config` – JWT, filtros, SecurityFilterChain, OpenAPI, seed de dados
- `dto` / `mapper` – DTOs de request/response com MapStruct

### Evolução
- Troca de H2 por outro banco: ajustar `spring.datasource` no `application.yml` (perfil `prod` de exemplo).
- OAuth2: adicionar `spring-boot-starter-oauth2-resource-server/authorization-server` e estender `SecurityConfig`.
- Docker: adicionar Dockerfile apontando para o fat jar gerado por `mvn clean package`.
