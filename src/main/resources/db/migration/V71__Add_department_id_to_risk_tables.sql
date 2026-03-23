-- V71__Add_department_id_to_risk_tables.sql
-- 为风控告警和风控规则表添加部门ID字段，用于数据权限过滤

ALTER TABLE risk_alerts ADD COLUMN department_id BIGINT;
ALTER TABLE risk_rules ADD COLUMN department_id BIGINT;

-- 为已有数据设置默认值（可选：根据实际业务需求调整）
-- 后续通过业务逻辑回填正确的department_id
