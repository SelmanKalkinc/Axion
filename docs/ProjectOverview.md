# Axion Microservices — Case Study Documentation

## Overview

**Axion Microservices** is a backend system built to demonstrate clean architecture, modular design, and microservice communication in a modern cloud-native environment.  
It is developed as part of the **Digitopia Backend Case Study** using **Kotlin + Spring Boot** and aims to showcase the candidate’s knowledge of RESTful APIs, JPA, relational modeling, validation, and service orchestration.

---

## Architecture Overview

### Core Technologies
| Layer | Technology                |
|--------|---------------------------|
| Language | Java (17), Kotlin (JDK 17) |
| Framework | Spring Boot               |
| ORM | JPA (Hibernate)           |
| Build Tool | Gradle                    |
| Database | PostgreSQL                |
| Messaging | Apache Kafka + Zookeeper  |
| Testing | JUnit 5                   |
| Documentation | Swagger / OpenAPI         |
| Deployment | Docker & Docker Compose   |
| Authentication | JWT     |

---

### Microservices
| Service | Port | Description |
|----------|------|-------------|
| **User Service** | 8081 | Manages users, authentication, and user-organization relations |
| **Organization Service** | 8082 | Handles organization records and queries |
| **Invitation Service** | 8083 | Manages user invitations and membership workflow |

Each service exposes a `/healtz` endpoint for health checks and runs independently.

---

### High-Level Architecture Diagram

```
           ┌─────────────────────┐
           │   API Gateway (*)   │
           └─────────┬───────────┘
                     │
        ┌────────────┼────────────┐
        │             │            │
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│ User Service│ │ Org Service │ │ Invitation  │
│  (8081)     │ │  (8082)     │ │  (8083)     │
└─────┬───────┘ └─────┬───────┘ └─────┬───────┘
      │               │               │
      │               │               │
      └──────────────► Kafka ◄────────┘
                      │
                 PostgreSQL
```

(*) API Gateway not implemented in this version, but easily integrable.

---

## Data Model Overview

Each entity includes audit fields:
```
id: UUID
createdAt: Date
updatedAt: Date
createdBy: UUID
updatedBy: UUID
```

### User Entity
- **Fields**: email, fullName, normalizedName, status, password, userRole, organizationIds
- **Relations**: Many-to-Many with Organization
- **Constraints**:
    - Unique email across all statuses
    - Full name must contain letters only
    - Normalized name auto-generated for search
- **Special Endpoints**:
    - `/users/{id}/organizations`
    - `/users/search?email=&normalizedName=`

---

### Organization Entity
- **Fields**: organizationName, normalizedOrganizationName, registryNumber, contactEmail, companySize, yearFounded
- **Relations**: Many-to-Many with User
- **Constraints**:
    - Unique registry number
    - Alphanumeric name
- **Special Endpoints**:
    - `/organizations/{registryNumber}`
    - `/organizations/search?name=&year=&size=`
    - `/organizations/{id}/users`

---

### Invitation Entity
- **Fields**: userId, organizationId, invitationMessage, status
- **Constraints**:
    - Only one **pending** invitation per user/org
    - **Rejected** invitations block reinvitation
    - Auto-expire after **7 days** via scheduled job
- **Special Endpoints**:
    - `/invitations/{id}/accept`
    - `/invitations/{id}/reject`

---

## Business Logic Summary

| Feature | Rule |
|----------|------|
| **User Email** | Unique across all users |
| **Organization Registry** | Must be unique |
| **Invitation Expiration** | Scheduled daily; auto-EXPIRE after 7 days |
| **Role Permissions** | (Optional) ADMIN > MANAGER > USER |
| **Audit Fields** | Auto-filled via JPA listeners |
| **Validation** | Regex for name, email; sanitized free text |
| **Pagination** | Applied in search endpoints |
| **Normalization** | Strings converted to lowercase ASCII for search |

---

## Inter-Service Communication

| Direction | Mechanism | Description |
|------------|------------|-------------|
| Invitation → User | Kafka Event | On ACCEPTED invitation, user added to organization |
| User ↔ Organization | REST Client | Services communicate via OpenFeign (or RestTemplate) |
| Scheduled Jobs | Spring Scheduler | Handles invitation expiration daily |

---

## Testing

| Type | Description |
|------|-------------|
| **Unit Tests** | Service and Repository layers |
| **Integration Tests** | API tests with MockMvc & H2 DB |
| **Test Profiles** | Uses `application-test.yml` with in-memory DB |

---

## Deployment via Docker Compose

### Run all services
```
docker-compose up -d --build
```

### Stop all
```
docker-compose down
```

### Included Services

| Container | Purpose |
|------------|----------|
| axion-postgres | Shared PostgreSQL database |
| axion-kafka | Kafka message broker |
| axion-zookeeper | Kafka coordinator |
| user-service | User microservice |
| organization-service | Organization microservice |
| invitation-service | Invitation microservice |

---

## API Documentation

All endpoints are documented and accessible via Swagger UI:

| Service | Swagger URL |
|----------|--------------|
| User Service | [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html) |
| Organization Service | [http://localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html) |
| Invitation Service | [http://localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html) |

---

## Design Decisions & Assumptions

- UUIDs auto-generated via Hibernate’s `UUIDGenerator`
- Timestamps handled via `@PrePersist` / `@PreUpdate`
- Free-text fields sanitized before persistence
- `organizationIds` stored as UUID list in UserService (for simplicity)
- Kafka ensures eventual consistency between services
- InvitationService uses `SYSTEM_USER_ID` for scheduled tasks
- Stateless design — scalable horizontally

---

## Local Development Guide

### Run a single service
```
./gradlew :user-service:bootRun
```

### Run tests
```
./gradlew test
```

### Build Docker image
```
docker build -t axion-user-service .
```

---

## Conclusion

The **Axion Microservices** project demonstrates:
- Scalable, decoupled microservice architecture
- Clean API design and entity validation
- Inter-service communication via REST and Kafka
- Production-ready setup with Docker and PostgreSQL
- Extensible foundation for cloud deployment

---

## Further Improvements
- Implement API Gateway for unified access
- Separated services for authentication and email handling
- Email verification on user registration
- Independent database per service