-- Script de seed para H2/PostgreSQL compatível com Spring Security (BCrypt).
-- Insere permissões, perfis e o usuário admin padrão (senha: Admin@123).

-- Permissões básicas de usuário/role/permission CRUD
MERGE INTO permissions (name, description, created_at, created_by) KEY(name) VALUES
  ('USER_CREATE', 'create user', CURRENT_TIMESTAMP, 'seed'),
  ('USER_READ', 'read user', CURRENT_TIMESTAMP, 'seed'),
  ('USER_UPDATE', 'update user', CURRENT_TIMESTAMP, 'seed'),
  ('USER_DELETE', 'delete user', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_CREATE', 'create role', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_READ', 'read role', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_UPDATE', 'update role', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_DELETE', 'delete role', CURRENT_TIMESTAMP, 'seed'),
  ('PERMISSION_CREATE', 'create permission', CURRENT_TIMESTAMP, 'seed'),
  ('PERMISSION_READ', 'read permission', CURRENT_TIMESTAMP, 'seed'),
  ('PERMISSION_UPDATE', 'update permission', CURRENT_TIMESTAMP, 'seed'),
  ('PERMISSION_DELETE', 'delete permission', CURRENT_TIMESTAMP, 'seed');

-- Perfis (roles)
MERGE INTO roles (name, description, created_at, created_by) KEY(name) VALUES
  ('ROLE_ADMIN', 'Administrador do sistema', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_MANAGER', 'Gerente', CURRENT_TIMESTAMP, 'seed'),
  ('ROLE_USER', 'Usuário padrão', CURRENT_TIMESTAMP, 'seed');

-- Associação ROLE_ADMIN -> todas as permissões
MERGE INTO roles_permissions (role_id, permission_id) KEY(role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p WHERE r.name = 'ROLE_ADMIN';

-- Associação ROLE_MANAGER -> permissões de usuário/role, sem gerenciar permissões
MERGE INTO roles_permissions (role_id, permission_id) KEY(role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON 1=1
WHERE r.name = 'ROLE_MANAGER' AND p.name NOT LIKE 'PERMISSION_%';

-- Associação ROLE_USER -> leitura de usuário
MERGE INTO roles_permissions (role_id, permission_id) KEY(role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.name = 'USER_READ' WHERE r.name = 'ROLE_USER';

-- Usuário admin padrão (senha já com hash BCrypt)
MERGE INTO users (username, email, first_name, last_name, password, level, enabled, locked, created_at, created_by)
KEY(username) VALUES ('admin', 'admin@local', 'Admin', 'User',
  '$2b$12$2uEQiAirxs9DAaNeluDQlusbII79Lje/DzLQUyuEvqFuPS1b3lsJa', 1, TRUE, FALSE, CURRENT_TIMESTAMP, 'seed');

-- Associação admin -> ROLE_ADMIN
MERGE INTO users_roles (user_id, role_id) KEY(user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.name = 'ROLE_ADMIN' WHERE u.username = 'admin';
