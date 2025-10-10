-- Enable pgcrypto extension (for UUID generation)
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Make sure audit_history_organization table exists
CREATE TABLE IF NOT EXISTS audit_history_organization (
                                                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_name VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    changed_fields JSONB,
    changed_by UUID,
    changed_at TIMESTAMP DEFAULT NOW()
    );

-- Function to log organization table changes
CREATE OR REPLACE FUNCTION log_organization_changes()
RETURNS TRIGGER AS $$
DECLARE
changes JSONB := '{}'::JSONB;
BEGIN
    -- Handle INSERT
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_history_organization (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'ORGANIZATION',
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
                'organization_name', jsonb_build_object('old', OLD.organization_name, 'new', NEW.organization_name),
                'normalized_organization_name', jsonb_build_object('old', OLD.normalized_organization_name, 'new', NEW.normalized_organization_name),
                'registry_number', jsonb_build_object('old', OLD.registry_number, 'new', NEW.registry_number),
                'contact_email', jsonb_build_object('old', OLD.contact_email, 'new', NEW.contact_email),
                'company_size', jsonb_build_object('old', OLD.company_size, 'new', NEW.company_size),
                'year_founded', jsonb_build_object('old', OLD.year_founded, 'new', NEW.year_founded)
            )
        );

INSERT INTO audit_history_organization (entity_name, entity_id, action, changed_fields, changed_by)
VALUES (
           'ORGANIZATION',
           NEW.id,
           'UPDATE',
           changes,
           NEW.updated_by
       );
RETURN NEW;
END IF;

    -- Handle DELETE
    IF TG_OP = 'DELETE' THEN
        INSERT INTO audit_history_organization (entity_name, entity_id, action, changed_fields, changed_by)
        VALUES (
            'ORGANIZATION',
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

-- Drop existing trigger if exists
DROP TRIGGER IF EXISTS trg_organization_audit ON organization;

-- Create the new trigger
CREATE TRIGGER trg_organization_audit
    AFTER INSERT OR UPDATE OR DELETE ON organization
    FOR EACH ROW
    EXECUTE FUNCTION log_organization_changes();
