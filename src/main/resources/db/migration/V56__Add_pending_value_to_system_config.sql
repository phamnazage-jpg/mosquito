-- 添加系统配置待审批字段（PostgreSQL不支持 AFTER 子句）
ALTER TABLE system_config ADD COLUMN IF NOT EXISTS pending_value TEXT DEFAULT NULL;
