-- Create organization table
CREATE TABLE organization (
                              id UUID PRIMARY KEY,
                              organization_name VARCHAR(255),
                              normalized_organization_name VARCHAR(255),
                              registry_number VARCHAR(255) UNIQUE NOT NULL,
                              contact_email VARCHAR(255),
                              company_size INTEGER,
                              year_founded INTEGER,
                              created_by UUID,
                              updated_by UUID,
                              created_at TIMESTAMP,
                              updated_at TIMESTAMP
);