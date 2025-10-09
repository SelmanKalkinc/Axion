-- Indexes for users table
CREATE INDEX IF NOT EXISTS idx_user_normalized_name ON users(normalized_name);
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);

-- Create table for user_organization_ids (no foreign key)
CREATE TABLE IF NOT EXISTS user_organization_ids (
                                                     user_id UUID NOT NULL,
                                                     organization_id UUID NOT NULL,
                                                     PRIMARY KEY (user_id, organization_id)
    );

-- Index for organization_id
CREATE INDEX IF NOT EXISTS idx_user_organization_ids ON user_organization_ids(organization_id);
