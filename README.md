# LearnSphere Backend

![Java 17](https://img.shields.io/badge/Java-17-orange) ![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F) ![Status: in development](https://img.shields.io/badge/status-in%20development-blue)

Backend for LearnSphere, a text-based learning platform where people take courses made of modules and lessons and track their progress. It is a personal project, built as Spring Boot microservices in one repository, to practise the design decisions behind a production backend.

## Target architecture

This is the design the project is growing into. The next section shows which parts exist today.

<img width="1006" alt="Target architecture: a client calls the API gateway, which routes to the user, course, content and search services. User, course and content each have their own database. The content service publishes events to a message queue, which feeds search, the learning tracker and streaks." src="https://github.com/user-attachments/assets/0f5594f4-297b-4aa7-a052-45944c0974f5" />

## What works today

| Component | Port | State |
| --- | --- | --- |
| `ls-service-discovery`: Eureka registry | 8761 | Working |
| `ls-user`: create, read, update, delete and page through users, stored in PostgreSQL | 8081 | Working, no authentication yet |
| Gateway | | Next |
| Course, Content and Learning Tracker services | | Planned for version 1 |
| Search and Streak services | | Later. Version 1 searches inside the Course service. |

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

## Design decisions

| Decision | Why | Trade-off |
| --- | --- | --- |
| Each service owns its data | A service can change its schema without breaking another one | No joins across services, so some reads need an extra call |
| REST when the caller needs an answer, events when others only need to react | Completing a lesson should still work when the streak service is down | Data that depends on events is updated a little later |
| One repository for all services | One place to build, review and version the whole system | Services are less isolated than in separate repositories |

The longer-term plan is in [blueprint.md](blueprint.md).

## Roadmap

Version 1:

1. Accounts: gateway, registration, login, CI build, Docker Compose and a first deployment
2. Publishing: courses with modules and lessons, approved by an admin
3. Learning: start a course, complete lessons and see progress
4. Search for courses and lessons, and course deletion

Automated tests are added with each feature.

Later: events between services, streaks, a separate search service and observability.

## Tech stack

**In use:** Java 17, Spring Boot 4.1, Spring Cloud Netflix Eureka, Spring Data JPA, PostgreSQL, springdoc OpenAPI, Lombok, Maven

**Planned for version 1:** Spring Cloud Gateway, Spring Security, Docker Compose, GitHub Actions

**Later:** Kafka, Elasticsearch
