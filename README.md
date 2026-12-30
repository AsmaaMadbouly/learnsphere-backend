# LearnSphere Backend

![Java 17](https://img.shields.io/badge/Java-17-orange) ![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F) ![Status: in development](https://img.shields.io/badge/status-in%20development-blue)

Backend for LearnSphere, a text-based learning platform where people take courses made of modules and lessons and track their progress. It is a personal project, built as Spring Boot microservices in one repository, to practise the design decisions behind a production backend.

## What works today

| Component | Port | State |
| --- | --- | --- |
| `ls-service-discovery`: Eureka registry | 8761 | Working |
| `ls-user`: create, read, update, delete and page through users, stored in PostgreSQL | 8081 | Working, no authentication yet |
| Gateway, Course and Content services | | Next |
| Search, Learning Tracker and Streak services | | Planned |

There are no automated tests yet. They are on the roadmap below.

## Run it locally

You need Java 17 or later, Maven and Docker. Run these from the repository root in a Bash shell (Git Bash works on Windows).

1. Start PostgreSQL, with a password of your choice:

   ```bash
   export USERS_DB_PASSWORD=choose-a-password
   docker run -d --name learnsphere-users-db -p 5432:5432 \
     -e POSTGRES_DB=users_db -e POSTGRES_USER=learnsphere \
     -e POSTGRES_PASSWORD="$USERS_DB_PASSWORD" postgres:16
   ```

2. Start service discovery:

   ```bash
   mvn -pl ls-service-discovery spring-boot:run
   ```

3. In a second terminal, export the same `USERS_DB_PASSWORD`, then start the user service:

   ```bash
   mvn -pl ls-services/ls-user spring-boot:run
   ```

4. Create a user:

   ```bash
   curl -X POST http://localhost:8081/users \
     -H "Content-Type: application/json" \
     -d '{"email":"sara@example.com","firstName":"Sara","lastName":"Ali","role":"USER"}'
   ```

   The response is the saved user with its `userId`.

You can also try every endpoint in [Swagger UI](http://localhost:8081/swagger/ls-user) and see the registered service in the [Eureka dashboard](http://localhost:8761).

## Target architecture

This is the design the project is growing into. The table above shows which parts exist.

<img width="1006" alt="Target architecture: a client calls the API gateway, which routes to the user, course, content and search services. User, course and content each have their own database. The content service publishes events to a message queue, which feeds search, the learning tracker and streaks." src="https://github.com/user-attachments/assets/0f5594f4-297b-4aa7-a052-45944c0974f5" />

## Design decisions

| Decision | Why | Trade-off |
| --- | --- | --- |
| Each service owns its data | A service can change its schema without breaking another one | No joins across services, so some reads need an extra call |
| REST when the caller needs an answer, events when others only need to react | Completing a lesson should still work when the streak service is down | Data that depends on events is updated a little later |
| One repository for all services | One place to build, review and version the whole system | Services are less isolated than in separate repositories |

The longer-term plan is in [blueprint.md](blueprint.md).

## Roadmap

1. Gateway, plus courses with modules and lessons
2. Login and roles
3. Lesson completion, course progress and search
4. Automated tests and a CI build
5. Docker setup and a first deployment
6. Later: events between services, streaks and observability

## Tech stack

**In use:** Java 17, Spring Boot 4.1, Spring Cloud Netflix Eureka, Spring Data JPA, PostgreSQL, springdoc OpenAPI, Lombok, Maven

**Planned:** Spring Cloud Gateway, Spring Security, Testcontainers, Docker, GitHub Actions, Kafka, Elasticsearch
