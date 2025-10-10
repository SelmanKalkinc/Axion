-- Enable pgcrypto extension (for UUID generation)
CREATE EXTENSION IF NOT EXISTS "pgcrypto";-- Ensure audit_history_invitation table exists

CREATE TABLE IF NOT EXISTS audit_history_invitation (
                                                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_name VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    changed_fields JSONB,
    changed_by UUID,
    changed_at TIMESTAMP DEFAULT NOW()
    );

-- Function to log invitation table changes
CREATE OR REPLACE FUNCTION log_invitation_changes()
RETURNS TRIGGER AS $$
DECLARE
changes JSONB := '{}'::JSONB;
BEGIN
    -- INSERT case
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_history_invitation (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'INVITATION',
            NEW.id,
            'INSERT',
            to_jsonb(NEW),
            NEW.created_by
        );
RETURN NEW;
END IF;

    -- UPDATE case
    IF TG_OP = 'UPDATE' THEN
        changes := jsonb_strip_nulls(
            jsonb_build_object(
                'invitation_message', jsonb_build_object('old', OLD.invitation_message, 'new', NEW.invitation_message),
                'status', jsonb_build_object('old', OLD.status, 'new', NEW.status),
                'updated_at', jsonb_build_object('old', OLD.updated_at, 'new', NEW.updated_at)
            )
        );

INSERT INTO audit_history_invitation (entity_name, entity_id, action, changed_fields, changed_by)
VALUES (
           'INVITATION',
           NEW.id,
           'UPDATE',
           changes,
           NEW.updated_by
       );
RETURN NEW;
END IF;

    -- DELETE case
    IF TG_OP = 'DELETE' THEN
        INSERT INTO audit_history_invitation (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'INVITATION',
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

-- Drop existing trigger if already exists
DROP TRIGGER IF EXISTS trg_invitation_audit ON invitation;

-- Create the new trigger
CREATE TRIGGER trg_invitation_audit
    AFTER INSERT OR UPDATE OR DELETE ON invitation
    FOR EACH ROW
    EXECUTE FUNCTION log_invitation_changes();
