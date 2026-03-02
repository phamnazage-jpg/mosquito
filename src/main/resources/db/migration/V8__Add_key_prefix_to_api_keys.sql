-- Add key_prefix column for API key prefix-based lookup and display
ALTER TABLE api_keys ADD COLUMN IF NOT EXISTS key_prefix VARCHAR(64);

