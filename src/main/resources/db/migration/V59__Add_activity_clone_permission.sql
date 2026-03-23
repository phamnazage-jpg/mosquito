-- V59: 添加活动复制权限
-- 用途: 新增activity.index.clone.ALL权限，用于活动复制操作
-- 注意: 此迁移可重复执行（幂等）

-- 检查权限是否已存在，不存在则插入
INSERT INTO sys_permission (id, permission_code, permission_name, module_code, resource_code, operation_code, data_scope, description, status, created_at)
SELECT 1000, 'activity.index.clone.ALL', '活动复制', 'activity', 'index', 'clone', 'ALL', '活动复制权限', 'ENABLED', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE permission_code = 'activity.index.clone.ALL');
