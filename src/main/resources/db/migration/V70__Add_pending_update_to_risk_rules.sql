-- V70: Add pending_update column to risk_rules table
-- Fix: 风控规则更新审批通过后未生效问题

ALTER TABLE risk_rules ADD COLUMN pending_update TEXT DEFAULT NULL;

CREATE INDEX IF NOT EXISTS idx_risk_rules_pending_update ON risk_rules(pending_update);
