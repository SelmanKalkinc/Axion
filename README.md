# Axion – Backend Case Study

Axion is a modular backend system developed as part of the **Digitopia Backend Developer Case Study**.  
It consists of three microservices communicating via REST and Kafka:

- **User Service** – User management, authentication, and JWT-based authorization
- **Organization Service** – Organization and membership management
- **Invitation Service** – User invitations and event-driven communication

---

### Local Development
Each service can be run locally using **Docker Compose**.  
See the detailed documentation under [`/docs`](./docs) for setup, environment configuration, and API details.

---

### Test Accounts
**Admin**
- Email: `admin@axion.com`
- Password: `12345`

**Test Users**
- Email: `user1@axion.com` / Password: `user123`
- Email: `user2@axion.com` / Password: `user123`

---

### Documentation
Full technical and architectural details can be found in the [`/docs`](./docs) folder.
