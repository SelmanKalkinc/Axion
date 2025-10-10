-- Enable pgcrypto extension (for UUID generation)
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Create audit_history_user table (if not exists)
CREATE TABLE IF NOT EXISTS audit_history_user (
                                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_name VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    changed_fields JSONB,
    changed_by UUID,
    changed_at TIMESTAMP DEFAULT NOW()
    );

-- Function to log user table changes
CREATE OR REPLACE FUNCTION log_user_changes()
RETURNS TRIGGER AS $$
DECLARE
changes JSONB := '{}'::JSONB;
BEGIN
    -- Handle INSERT
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_history_user (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'USER',
            NEW.id,
            'INSERT',
            to_jsonb(NEW),
            NEW.created_by
        );
RETURN NEW;
END IF;

    -- Handle UPDATE
    IF TG_OP = 'UPDATE' THEN
        changes := jsonb_strip_nulls(
            jsonb_build_object(
                'email', jsonb_build_object('old', OLD.email, 'new', NEW.email),
                'status', jsonb_build_object('old', OLD.status, 'new', NEW.status),
                'full_name', jsonb_build_object('old', OLD.full_name, 'new', NEW.full_name),
                'normalized_name', jsonb_build_object('old', OLD.normalized_name, 'new', NEW.normalized_name),
                'user_role', jsonb_build_object('old', OLD.user_role, 'new', NEW.user_role)
            )
        );

INSERT INTO audit_history_user (entity_name, entity_id, action, changed_fields, changed_by)
VALUES (
           'USER',
           NEW.id,
           'UPDATE',
           changes,
           NEW.updated_by
       );
RETURN NEW;
END IF;

    -- Handle DELETE
    IF TG_OP = 'DELETE' THEN
        INSERT INTO audit_history_user (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'USER',
            OLD.id,
            'DELETE',
            to_jsonb(OLD),
            OLD.updated_by
        );
RETURN OLD;
END IF;

RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Create the trigger on users table
DROP TRIGGER IF EXISTS trg_user_audit ON users;

CREATE TRIGGER trg_user_audit
    AFTER INSERT OR UPDATE OR DELETE ON users
    FOR EACH ROW
    EXECUTE FUNCTION log_user_changes();
