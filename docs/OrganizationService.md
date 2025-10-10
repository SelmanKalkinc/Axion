# Organization Service Documentation
`
## Entity: Organization

| Field Name                   | Type      | Required | Constraints / Validation              | Description |
|-------------------------------|----------|----------|---------------------------------------|------------|
| id                            | UUID     | ✅       | Primary Key, auto-generated           | Unique identifier for the organization |
| organizationName              | String   | ✅       | Letters/numbers only                  | Name of the organization |
| normalizedOrganizationName    | String   | ✅       | Lowercase, alphanumeric, ASCII-only, indexed | Normalized name for search purposes |
| registryNumber                | String   | ✅       | Unique                                | Official registry number |
| contactEmail                  | String   | ❌       | Valid email format                    | Contact email of the organization |
| companySize                   | Integer  | ❌       | -                                     | Size of the company |
| yearFounded                   | Integer  | ❌       | -                                     | Year the company was founded |
| createdAt                     | DateTime | ✅       | Auto-generated                        | Timestamp of creation |
| updatedAt                     | DateTime | ✅       | Auto-updated                          | Timestamp of last update |
| createdBy                     | UUID     | ❌       | FK: User.id                           | ID of user who created this record |
| updatedBy                     | UUID     | ❌       | FK: User.id                           | ID of user who last updated this record |
`
---

## Relationships
- **Organization ↔ User**: Many-to-Many via UserClient integration

---

## Business Rules
- Only ADMIN users can create or delete organizations.
- Registry number must be unique across all organizations.
- Organization names are normalized (lowercase, alphanumeric) for search.
- Users can fetch all organizations by ID(s) or search by name, year founded, or company size.
- Organizations can have multiple users assigned (fetched via UserClient).

---

## Endpoints

For full endpoint details, request/response models, and status codes, see Swagger UI: http://localhost:8082/swagger-ui/index.html

| Endpoint                          | Method | Description                                       |
|----------------------------------|--------|---------------------------------------------------|
| /organizations                    | POST   | Create a new organization                         |
| /organizations                    | GET    | Get all organizations                             |
| /organizations/{registryNumber}   | GET    | Get organization by registry number              |
| /organizations/search             | GET    | Search organizations by name, year, or size      |
| /organizations/{id}/users         | GET    | Get all users belonging to an organization       |
| /organizations/{id}               | DELETE | Delete an organization                            |
| /healtz                            | GET    | Health check                                     |

---
## Database / Migration Notes

- The audit_history_organization table and its trigger (trg_organization_audit) were added via Flyway migration.
- This ensures all changes (INSERT, UPDATE, DELETE) on the organization table are automatically logged with changed fields, actor (changed_by), and timestamp (changed_at).

---

## Assumptions

- Organization ID is generated automatically as UUID using Hibernate UUIDGenerator.
- NormalizedOrganizationName is generated automatically as lowercase, alphanumeric, ASCII-only for search.
- Only ADMIN users are allowed to create or delete organizations.
- Organization search supports optional filtering by name, year founded, and company size.
- UserClient is used to fetch users belonging to an organization.
- CreatedBy and UpdatedBy fields reference UUIDs of users performing the action.
- createdAt and updatedAt timestamps are automatically populated using JPA lifecycle callbacks.
- Deletion is permanent; no soft delete implemented in this version.
- `normalizedOrganizationName` field has a DB index to improve search performance by normalized full name.
- OrganizationRepository.searchOrganizations uses a custom JPQL query with optional parameters:
  - If `name` is null, the name filter is ignored.
  - If `year` is null, the yearFounded filter is ignored.
  - If `size` is null, the companySize filter is ignored.
  - The query performs a case-insensitive search on normalizedOrganizationName.
  - This approach allows flexible searching without requiring all parameters.

