-- V87: 修正V85中风控角色细粒度权限映射错误
-- 问题: V85使用role_id=11/12分配风控权限，但根据V26定义:
--   role_id=8  risk_manager (风控经理)
--   role_id=13 risk_specialist (风控专员)
--   role_id=11 是 marketing_specialist (市场专员) - 误赋予了风控权限
--   role_id=12 是 finance_specialist (财务专员) - 误赋予了风控权限
-- 解决方案: 通过role_code关联修正映射，使用role_code而非硬编码role_id

-- 1. 移除role_id=11(市场专员)的风控错误权限
DELETE FROM sys_role_permission
WHERE role_id = 11
AND permission_id IN (
    SELECT id FROM sys_permission
    WHERE permission_code IN ('risk.detail.view.ALL', 'risk.alert.handle.ALL')
);

-- 2. 移除role_id=12(财务专员)的风控错误权限
DELETE FROM sys_role_permission
WHERE role_id = 12
AND permission_id IN (
    SELECT id FROM sys_permission
    WHERE permission_code IN ('risk.detail.view.ALL', 'risk.alert.handle.ALL')
);

-- 3. 为风控经理(role_code=risk_manager)分配风控细粒度权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
CROSS JOIN sys_permission p
WHERE r.role_code = 'risk_manager'
AND p.permission_code IN ('risk.detail.view.ALL', 'risk.alert.handle.ALL')
AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);

-- 4. 为风控专员(role_code=risk_specialist)分配风控细粒度权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
CROSS JOIN sys_permission p
WHERE r.role_code = 'risk_specialist'
AND p.permission_code IN ('risk.detail.view.ALL', 'risk.alert.handle.ALL')
AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
);
