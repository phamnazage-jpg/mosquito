-- Add activity_id column to api_keys for linking to activities
ALTER TABLE api_keys ADD COLUMN IF NOT EXISTS activity_id BIGINT;

