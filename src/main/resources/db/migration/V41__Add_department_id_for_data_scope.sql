-- 添加部门ID字段用于数据权限过滤
ALTER TABLE user_rewards ADD COLUMN department_id BIGINT DEFAULT NULL;

-- 添加索引以提升按部门查询的性能
CREATE INDEX idx_user_rewards_department ON user_rewards(department_id);
