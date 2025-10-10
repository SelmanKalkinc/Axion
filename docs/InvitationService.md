# Invitation Service Documentation

## Entity: Invitation

| Field Name         | Type        | Required | Constraints / Validation                        | Description |
|-------------------|------------|----------|-------------------------------------------------|------------|
| id                 | UUID       | ✅       | Primary Key, auto-generated                     | Unique identifier for the invitation |
| userId             | UUID       | ✅       | FK: User.id, indexed                            | ID of the invited user |
| organizationId     | UUID       | ✅       | FK: Organization.id, indexed                    | ID of the organization sending the invitation |
| invitationMessage  | String     | ❌       | Optional                                        | Message included with the invitation |
| status             | Enum       | ✅       | [PENDING, ACCEPTED, REJECTED, EXPIRED], indexed | Current status of the invitation |
| createdAt          | DateTime   | ✅       | Auto-generated, indexed                                | Timestamp when invitation was created |
| updatedAt          | DateTime   | ✅       | Auto-updated                                    | Timestamp of last update |
| createdBy          | UUID       | ✅       | FK: User.id or SYSTEM_USER_ID                   | Who created the invitation |
| updatedBy          | UUID       | ✅       | FK: User.id or SYSTEM_USER_ID                   | Who last updated the invitation |

---

## Relationships
- **Invitation ↔ User**: Many-to-One (user receives multiple invitations)
- **Invitation ↔ Organization**: Many-to-One (organization sends multiple invitations)

---

## Business Rules
- Only ADMIN or MANAGER users can create invitations.
- Only one PENDING invitation per user per organization is allowed.
- Users cannot be reinvited if their last invitation was REJECTED.
- Invitations automatically expire after 7 days.
- Users can only accept or reject their own invitations.

---

## Endpoints

For full endpoint details, request/response models, and status codes, see Swagger UI: http://localhost:8083/swagger-ui/index.html

| Endpoint                    | Method | Description                                 |
|------------------------------|--------|---------------------------------------------|
| /invitations                 | POST   | Create a new invitation                     |
| /invitations/{id}/accept     | PATCH  | Accept an invitation                        |
| /invitations/{id}/reject     | PATCH  | Reject an invitation                        |
| /healtz                      | GET    | Health check                                |

---

## Database / Migration Notes
- The audit_history_invitation table and its trigger (trg_invitation_audit) were added via Flyway migration.
- This ensures all changes (INSERT, UPDATE, DELETE) on the invitation table are automatically logged with changed fields, actor (changed_by), and timestamp (changed_at).

---

## Assumptions

- Invitation ID is generated automatically as UUID.
- createdAt and updatedAt timestamps are automatically set at creation and update time using default Kotlin initialization.
- SYSTEM_USER_ID (`00000000-0000-0000-0000-000000000000`) is used for scheduled tasks like expiring invitations.
- Expiration is enforced via a daily scheduled job using Spring `@Scheduled`.
- Kafka is used to notify other services when an invitation is accepted; the message contains userId and organizationId.
- Pending invitation check is performed before creation to prevent duplicates.
- Last invitation rejection prevents reinviting the same user to the same organization.
- Users cannot manipulate invitations they do not own.
