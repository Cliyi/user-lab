-- 实验四：账号、角色、权限初始化脚本（首次执行；不要重复执行）
USE user_lab;

CREATE TABLE auth_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE role (id BIGINT PRIMARY KEY AUTO_INCREMENT, code VARCHAR(40) NOT NULL UNIQUE);
CREATE TABLE permission (id BIGINT PRIMARY KEY AUTO_INCREMENT, code VARCHAR(80) NOT NULL UNIQUE);
CREATE TABLE auth_user_role (
  user_id BIGINT NOT NULL, role_id BIGINT NOT NULL,
  PRIMARY KEY(user_id, role_id),
  FOREIGN KEY(user_id) REFERENCES auth_user(id), FOREIGN KEY(role_id) REFERENCES role(id)
);
CREATE TABLE role_permission (
  role_id BIGINT NOT NULL, permission_id BIGINT NOT NULL,
  PRIMARY KEY(role_id, permission_id),
  FOREIGN KEY(role_id) REFERENCES role(id), FOREIGN KEY(permission_id) REFERENCES permission(id)
);

INSERT INTO role(code) VALUES ('ADMIN'), ('VIEWER');
INSERT INTO permission(code) VALUES ('user:read'), ('user:write'), ('ai:ask');
INSERT INTO role_permission(role_id, permission_id)
SELECT r.id, p.id FROM role r CROSS JOIN permission p
WHERE r.code='ADMIN' OR (r.code='VIEWER' AND p.code IN ('user:read','ai:ask'));

-- 下列两句中的摘要必须由 PasswordHashTest 现场生成后替换，不要把真实哈希写入仓库：
-- INSERT INTO auth_user(username,password_hash) VALUES ('admin','替换为管理员BCrypt摘要'), ('viewer','替换为普通用户BCrypt摘要');
-- INSERT INTO auth_user_role(user_id,role_id)
-- SELECT u.id,r.id FROM auth_user u JOIN role r
-- ON (u.username='admin' AND r.code='ADMIN') OR (u.username='viewer' AND r.code='VIEWER');
