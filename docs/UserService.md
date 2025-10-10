# User Service Documentation
`
## Entity: User

| Field Name       | Type        | Required | Constraints / Validation                       | Description |
|-----------------|------------|----------|------------------------------------------------|------------|
| id              | UUID       | ✅       | Primary Key, auto-generated                    | Unique identifier for the user |
| email           | String     | ✅       | Unique, valid email format, indexed            | User's email |
| fullName        | String     | ✅       | Letters only, no numbers or special characters | Full name of the user |
| normalizedName  | String     | ✅       | Lowercase, alphanumeric, ASCII-only, indexed   | Normalized version of full name for search |
| status          | Enum       | ✅       | [ACTIVE, PENDING, DEACTIVATED, DELETED]        | Current status of the user |
| userRole        | Enum       | ❌       | [ADMIN, MANAGER, USER]                         | Role of the user (optional) |
| password        | String     | ✅       | Minimum length / hashed in DB                  | User password |
| organizationIds | List<UUID> | ❌       | Indexed                                        | IDs of organizations the user belongs to |
| createdAt       | DateTime   | ✅       | Auto-generated                                 | Timestamp of creation |
| updatedAt       | DateTime   | ✅       | Auto-updated                                   | Timestamp of last update |
| createdBy       | UUID       | ❌       | FK: User.id                                    | ID of user who created this record |
| updatedBy       | UUID       | ❌       | FK: User.id                                    | ID of user who last updated this record |

---`

## Relationships
- **User ↔ Organization**: Many-to-Many via `organizationIds`
- **User ↔ Invitation**: One-to-Many

---

## Business Rules

- Email must be unique across all users.
- Full name can only contain letters (validated at service level).
- Normalized name is automatically generated as lowercase, alphanumeric, ASCII-only for search purposes.
- Users can only update their own information.
- Only ADMIN users can create other ADMIN users.
- Users with status DEACTIVATED or DELETED cannot log in.
- User can belong to multiple organizations (via invitations and assignment).

---

## Auth Request Models

### RegisterRequest
```json
{
  "email": "user@example.com",
  "password": "securePassword123",
  "fullName": "John Doe"
}
```
### LoginRequest
```json
{
  "email": "user@example.com",
  "password": "securePassword123"
}
```
### Endpoints

For full endpoint details, request/response models, and status codes, see Swagger UI: http://localhost:8081/swagger-ui/index.html

| Endpoint                     | Method | Description                                |
|-------------------------------|--------|--------------------------------------------|
| /users/register               | POST   | Register a new user                        |
| /users/login                  | POST   | Authenticate a user                        |
| /users/{id}                   | GET    | Get user by ID                             |
| /users/{id}                   | PUT    | Update user by ID                          |
| /users/{id}                   | DELETE | Delete/deactivate user                     |
| /users/search                 | GET    | Search users by email or normalized name   |
| /users/{id}/organizations     | GET    | Get all organizations a user belongs to   |
| /healtz                       | GET    | Health check                               |


## Database / Migration Notes
- The audit_history_user table and its trigger (trg_user_audit) were added via Flyway migration
- This ensures all changes (INSERT, UPDATE, DELETE) on the users table are automatically logged with changed fields, actor (changed_by), and timestamp (changed_at).

---

## Assumptions

- User ID is generated automatically as UUID using Hibernate UUIDGenerator.
- Password is required and stored as a hashed value; never returned in responses.
- organizationIds is stored as a list of UUIDs instead of a full join table for simplicity.
- CreatedBy and UpdatedBy are UUIDs referencing the user who performed the action.
- Status defaults to PENDING on registration unless created by ADMIN.
- UserService listens to Kafka events for invitations.
- When a user accepts an invitation (ACCEPTED), the corresponding organization is automatically added to the user's organizationIds list.
- UserService fetches organization details via OrganizationClient (Organization Service integration).
- Search endpoints use pagination (Pageable) to return results in pages.
- `normalizedName` field has a DB index to improve search performance by normalized full name.