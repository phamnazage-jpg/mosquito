-- 添加优惠券相关字段到user_rewards表
ALTER TABLE user_rewards ADD COLUMN coupon_batch_id VARCHAR(64) DEFAULT NULL;
ALTER TABLE user_rewards ADD COLUMN coupon_code VARCHAR(64) DEFAULT NULL;
ALTER TABLE user_rewards ADD COLUMN coupon_value VARCHAR(64) DEFAULT NULL;

-- 添加索引
CREATE INDEX idx_user_rewards_coupon_batch ON user_rewards(coupon_batch_id);
