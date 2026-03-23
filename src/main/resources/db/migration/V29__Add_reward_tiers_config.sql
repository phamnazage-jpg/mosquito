-- 添加阶梯奖励配置和多级衰减奖励配置字段到activities表
ALTER TABLE activities ADD COLUMN reward_tiers_config TEXT DEFAULT NULL;
ALTER TABLE activities ADD COLUMN multi_level_reward_config TEXT DEFAULT NULL;
