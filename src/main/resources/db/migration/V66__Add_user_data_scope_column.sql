-- V66: 为用户表添加数据权限范围字段
-- 用途: 支持为用户配置个人数据权限范围

-- MySQL 兼容方式
ALTER TABLE sys_user ADD COLUMN data_scope VARCHAR(20) DEFAULT 'OWN';
COMMENT ON COLUMN sys_user.data_scope IS '数据权限范围: ALL/DEPARTMENT/OWN';
