-- V72__Add_department_id_to_audit_log.sql
-- 为审计日志表添加部门ID字段，用于数据权限过滤

ALTER TABLE sys_audit_log ADD COLUMN department_id BIGINT;
