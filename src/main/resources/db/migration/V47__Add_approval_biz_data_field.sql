-- 添加审批记录业务扩展字段
-- 版本: V47
-- 描述: 为sys_approval_record表添加biz_data字段用于存储业务扩展数据

ALTER TABLE sys_approval_record ADD COLUMN biz_data VARCHAR(2000) DEFAULT NULL;
COMMENT ON COLUMN sys_approval_record.biz_data IS '业务扩展数据(JSON格式)';
