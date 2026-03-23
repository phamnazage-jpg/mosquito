-- 为 daily_activity_stats 表添加独立访客(UV)统计字段
ALTER TABLE daily_activity_stats ADD COLUMN IF NOT EXISTS unique_visitors INTEGER NOT NULL DEFAULT 0;
