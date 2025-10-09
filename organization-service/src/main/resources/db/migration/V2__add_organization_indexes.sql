-- Create index on normalized_organization_name for search performance
CREATE INDEX idx_organization_normalized_name ON organization(normalized_organization_name);
