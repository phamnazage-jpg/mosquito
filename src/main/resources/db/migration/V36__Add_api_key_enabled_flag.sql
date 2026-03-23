-- Add enabled field to api_keys table for enable/disable functionality
ALTER TABLE api_keys ADD COLUMN enabled BOOLEAN DEFAULT TRUE;
