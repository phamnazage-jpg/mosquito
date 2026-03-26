-- V88: Enforce sys_audit_log immutability constraint
-- PRD requires: sys_audit_log table prohibits UPDATE/DELETE (only INSERT and SELECT allowed)
-- Creates PostgreSQL triggers to prevent illegal modifications to audit logs
-- This migration is a no-op on H2 (H2 does not support PostgreSQL trigger syntax)

DO $$
BEGIN
    -- Create trigger function: prevent UPDATE
    CREATE OR REPLACE FUNCTION trg_prevent_audit_log_update()
    RETURNS TRIGGER
    LANGUAGE plpgsql
    AS $func$
    BEGIN
        RAISE EXCEPTION 'Cannot update sys_audit_log: records are immutable. Attempted to modify id=%', OLD.id
            USING HINT = 'Audit log records cannot be modified after insertion per PRD security requirements';
        RETURN NULL;
    END;
    $func$;

    -- Create trigger function: prevent DELETE
    CREATE OR REPLACE FUNCTION trg_prevent_audit_log_delete()
    RETURNS TRIGGER
    LANGUAGE plpgsql
    AS $func$
    BEGIN
        RAISE EXCEPTION 'Cannot delete from sys_audit_log: records are immutable. Attempted to delete id=%', OLD.id
            USING HINT = 'Audit log records cannot be deleted after insertion per PRD security requirements';
        RETURN NULL;
    END;
    $func$;

    -- Drop existing triggers with same name if exists
    DROP TRIGGER IF EXISTS trg_prevent_audit_log_update ON sys_audit_log;
    DROP TRIGGER IF EXISTS trg_prevent_audit_log_delete ON sys_audit_log;

    -- Create UPDATE trigger
    CREATE TRIGGER trg_prevent_audit_log_update
        BEFORE UPDATE ON sys_audit_log
        FOR EACH ROW
        EXECUTE FUNCTION trg_prevent_audit_log_update();

    -- Create DELETE trigger
    CREATE TRIGGER trg_prevent_audit_log_delete
        BEFORE DELETE ON sys_audit_log
        FOR EACH ROW
        EXECUTE FUNCTION trg_prevent_audit_log_delete();
END;
$$;
