-- V78: 审计日志数据库层防篡改约束
-- PRD要求: sys_audit_log表不可UPDATE/DELETE（仅允许INSERT和SELECT）
-- 使用PostgreSQL触发器实现，在应用层哈希链基础上增加数据库层强约束
-- H2兼容版本：由于H2不支持PostgreSQL的CREATE FUNCTION和触发器语法，此迁移在H2上为空操作
-- 注意：在生产环境（PostgreSQL）上会执行完整的触发器逻辑

-- H2数据库跳过PostgreSQL特有语法
-- 在H2上，防篡改逻辑由应用层哈希链实现
