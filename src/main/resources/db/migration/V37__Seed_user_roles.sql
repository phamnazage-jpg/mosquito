-- V37: 添加用户角色关联种子数据
-- 为默认用户分配角色，建立登录用户与角色的真实关联
-- 用户ID与AuthService中的用户ID对应

-- 先清理可能存在的旧数据
DELETE FROM sys_user_role WHERE user_id IN (1, 2, 3, 4);

-- 超级管理员 (user_id=1) -> 超级管理员角色 (role_id=1)
INSERT INTO sys_user_role (user_id, role_id, created_at) VALUES (1, 1, CURRENT_TIMESTAMP);

-- 运营经理 (user_id=2) -> 运营经理角色 (role_id=4)
INSERT INTO sys_user_role (user_id, role_id, created_at) VALUES (2, 4, CURRENT_TIMESTAMP);

-- 市场专员 (user_id=3) -> 市场专员角色 (role_id=11)
INSERT INTO sys_user_role (user_id, role_id, created_at) VALUES (3, 11, CURRENT_TIMESTAMP);

-- 审计员 (user_id=4) -> 审计员角色 (role_id=15)
INSERT INTO sys_user_role (user_id, role_id, created_at) VALUES (4, 15, CURRENT_TIMESTAMP);
