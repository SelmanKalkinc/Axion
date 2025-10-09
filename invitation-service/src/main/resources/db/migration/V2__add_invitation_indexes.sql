-- Composite index for retrieving last invitation per user+organization
CREATE INDEX idx_invitation_user_org_createdat
    ON invitation (user_id, organization_id, created_at DESC);

-- Single-column index for filtering by status in expire job
CREATE INDEX idx_invitation_status
    ON invitation (status);

CREATE UNIQUE INDEX IF NOT EXISTS unique_pending_invitation_per_user_org
    ON invitation (user_id, organization_id)
    WHERE status = 'PENDING';
