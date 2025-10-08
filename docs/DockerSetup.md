# Axion Microservices — Docker Compose Setup

This document describes how to run the **Axion microservices architecture** locally or in a CI environment using Docker Compose.  
It includes PostgreSQL, Kafka, Zookeeper, and the three main services: **User**, **Organization**, and **Invitation**.

---

## Running the Services

Start all services:
```
docker-compose up -d --build
```

View logs:
```
docker-compose logs -f
```

Stop all containers:
```
docker-compose down
```

---

## Exposed Ports

| Service              | Port | Description            |
|----------------------|------|------------------------|
| PostgreSQL           | 5432 | Database               |
| Zookeeper            | 2181 | Kafka coordinator      |
| Kafka                | 9092 | Message broker         |
| User Service         | 8081 | User management API    |
| Organization Service | 8082 | Organization API       |
| Invitation Service   | 8083 | Invitation API         |

---

## Useful Commands

**Connect to the PostgreSQL database:**
```
docker exec -it axion-postgres psql -U postgres -d axion
```

**List Kafka topics:**
```
docker exec -it axion-kafka bash
kafka-topics.sh --bootstrap-server kafka:9092 --list
```

---

## Notes

- Each microservice runs under the `docker` Spring profile.
- Unit and integration tests use `application-test.yml` (with H2 in-memory DB).
- Services start in dependency order using `depends_on`.
- The `pgdata` volume ensures database persistence between runs.
- Kafka and Zookeeper are required for inter-service message communication.

---

## Summary

This setup allows developers to spin up the full Axion microservice ecosystem with a single command.  
It’s ideal for **local development**, **integration testing**, or **demo environments**.

---