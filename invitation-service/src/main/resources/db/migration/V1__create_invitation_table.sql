CREATE TABLE IF NOT EXISTS invitation (
                                          id UUID PRIMARY KEY,
                                          user_id UUID NOT NULL,
                                          organization_id UUID NOT NULL,
                                          invitation_message TEXT,
                                          status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    created_by UUID NOT NULL,
    updated_by UUID NOT NULL
    );