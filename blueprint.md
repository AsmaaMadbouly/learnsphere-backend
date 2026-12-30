# LearnSphere — E2E Project Blueprint

## 1. Project Overview

**LearnSphere** is a text-based learning platform inspired by platforms like Educative.

Users can:

* Register and authenticate
* Browse courses
* Read text-based lessons
* Track learning progress
* Continue learning from where they stopped
* Maintain learning streaks
* Search courses and content
* Save content

### Engineering Goals

* Java
* Spring Boot
* Maven
* Microservices
* Monorepo
* REST APIs
* Kafka / Event-driven communication
* PostgreSQL
* Cassandra
* TDD
* Integration Testing
* Docker
* CI/CD
* Observability
* GitHub Copilot-assisted development

---

# 2. Architecture

```text
                         Client
                           |
                           v
                       API Gateway
                           |
        +------------------+------------------+
        |         |        |        |         |
        v         v        v        v         v
      User      Course   Content  Learning   Search
    Service    Service  Service   Tracker    Service
                                      |
                                      v
                                Streak Service

                    +-------------------+
                    |       Kafka       |
                    +-------------------+
                       ^     ^      ^
                       |     |      |
                    Events from services
```

---

# 3. Microservices

## Gateway

Responsible for:

* API routing
* Authentication integration
* Cross-cutting request concerns

No business logic.

## User Service

Responsible for:

* User registration
* Authentication
* User profile
* Authorization

Owns users data.

## Course Service

Responsible for:

* Course catalog
* Courses
* Sections
* Lesson references
* Course publishing

Owns course data.

## Content Service

Responsible for:

* Text-based lessons
* Lesson content
* Content publishing

Owns content data.

## Learning Tracker Service

Responsible for:

* Lesson completion
* Course progress
* Continue learning
* Course completion

Owns learning-progress data.

## Streak Service

Responsible for:

* Learning streak calculation
* Streak history

Consumes learning events asynchronously.

## Search Service

Responsible for:

* Searching courses
* Searching lessons/content
* Maintaining a search index

Uses events to build its search projection.

---

# 4. Data Ownership

Each service owns its own data.

```text
User Service            → User DB
Course Service          → Course DB
Content Service         → Content DB
Learning Tracker        → Progress DB
Streak Service          → Streak DB
Search Service          → Search Index
```

Services must not directly access another service's database.

---

# 5. Communication

## Synchronous

Use REST when an immediate response is required.

Examples:

```text
Get course
Get lesson
Get users profile
Search
```

## Asynchronous

Use Kafka for events.

Examples:

```text
LessonCompleted
CoursePublished
LessonPublished
UserRegistered
```

Example:

```text
Learning Tracker
      |
      | LessonCompleted
      v
    Kafka
      |
      v
Streak Service
```

---

# 6. Core User Journey

The main E2E flow is:

```text
Register
   ↓
Login
   ↓
Browse Courses
   ↓
Open Course
   ↓
Read Lesson
   ↓
Complete Lesson
   ↓
Update Progress
   ↓
Publish LessonCompleted
   ↓
Update Streak
```

This should be the primary E2E scenario.

---

# 7. API Scope

### User Service

```text
POST   /users
POST   /auth/login
GET    /users/{id}
PATCH  /users/{id}
```

### Course Service

```text
GET    /courses
GET    /courses/{courseId}
POST   /courses
PATCH  /courses/{courseId}
```

### Content Service

```text
GET    /lessons/{lessonId}
POST   /lessons
PATCH  /lessons/{lessonId}
```

### Learning Tracker

```text
GET    /learning/courses/{courseId}/progress
GET    /learning/continue
POST   /learning/lessons/{lessonId}/complete
```

### Streak

```text
GET    /streak
```

### Search

```text
GET    /search?q={query}
```

---

# 8. Testing Strategy

Use TDD:

```text
Requirement
    ↓
Test
    ↓
Implementation
    ↓
Refactor
```

## Unit Tests

Test:

* Business rules
* Progress calculation
* Streak calculation
* Validation

## Integration Tests

Test:

* PostgreSQL
* Kafka
* Repositories
* External infrastructure

Use Testcontainers where appropriate.

## API Tests

Test:

* Request validation
* HTTP status codes
* Response contracts
* Error handling

## Contract Tests

Test communication contracts between services/events where needed.

---

# 9. Repository Structure

```text
learnsphere/
│
├── gateway/
├── service-discovery/
├── services/
│   ├── users-service/
│   ├── course-service/
│   ├── content-service/
│   ├── learning-tracker-service/
│   ├── streak-service/
│   └── search-service/
│   └── pom.xml
│
│
├── docs/
│   ├── architecture/
│   └── adr/
│
├── .github/
│   └── workflows/
|   └── copilot-instructions.md
│
├── docker-compose.yml
└── README.md
```

---

# 10. Service Architecture

Keep each service simple:

```text
API
 ↓
Application
 ↓
Domain
 ↓
Infrastructure
```

Avoid unnecessary layers and abstractions.

---

# 11. Database & Migration

Use:

* PostgreSQL
* Cassandra
* Flyway

Each service owns its schema and migrations.

Avoid shared databases between services.

---

# 12. Security

Implement:

* Authentication
* JWT
* Authorization
---

# 13. Event Design

Events should contain:

```text
eventId
eventType
timestamp
service provider
payload
```

Important considerations:

* Idempotency
* Duplicate events
* Retry handling
* Dead-letter topics

---

# 14. Observability

Implement:

### Logging

Structured logs with:

```text
timestamp
service
level
correlationId
traceId
message
```

### Metrics

Track:

* Request count
* Request latency
* Error rate
* Kafka consumer lag
* Database health

### Tracing

Trace requests across services.

```text
Gateway
  ↓
Course Service
  ↓
Content Service
```

---

# 15. Resilience

Consider:

* Timeouts
* Retries
* Circuit breakers
* Kafka retries
* Dead-letter topics
* Idempotent consumers

Example requirement:

> A Streak Service failure must not prevent a users from completing a lesson.

---

# 16. CI/CD

Pull Request pipeline:

```text
Build
 ↓
Unit Tests
 ↓
Integration Tests
 ↓
Static Analysis
 ↓
Docker Build
```

Main branch:

```text
Build
 ↓
Test
 ↓
Containerize
 ↓
Deploy
```

---

# 17. Docker

The platform should be runnable locally with:

```bash
docker compose up
```

Initial infrastructure:

* PostgreSQL
* Cassandra
* Kafka
* Search infrastructure
* Application services
* Gateway

---

# 18. Documentation

Maintain:

```text
README.md
ARCHITECTURE.md
TESTING.md
DEVELOPMENT.md
```

Architecture Decision Records:

```text
docs/adr/

ADR-001 Microservices Architecture
ADR-002 Monorepo
ADR-003 Database Ownership
ADR-004 REST vs Events
ADR-005 Kafka
ADR-006 Search Projection
ADR-007 Authentication
```

Each ADR should document:

```text
Context
Decision
Alternatives
Trade-offs
Consequences
```

---

# 19. Development Strategy

Build **vertically**, not horizontally.

Instead of building all services first:


Recommended order:

```text
1. Architecture & Repository Foundation
2. User Service
3. Course Service
4. Content Service
5. Learning Tracker
6. Kafka + Streak Service
7. Search Service
8. Security Hardening
9. Observability
10. CI/CD
11. Documentation & Portfolio Polish
```

---

# 20. GitHub Copilot Usage

GitHub Copilot should be used as an **implementation assistant**, not the architect.

Workflow:

```text
Define requirement
      ↓
Define acceptance criteria
      ↓
Define test
      ↓
Ask Copilot for implementation
      ↓
Review
      ↓
Run tests
      ↓
Refactor
```

The developer remains responsible for:

* Architecture
* Design decisions
* Business rules
* Testing strategy
* Security
* Code review
* Trade-offs

Create repository-level Copilot instructions covering:

* Java/Spring conventions
* TDD
* Testing
* Architecture boundaries
* API conventions
* Error handling
* Logging
* Security

---

# 21. Definition of Done

A feature is complete when:

* [ ] Requirement defined
* [ ] Acceptance criteria defined
* [ ] Tests written
* [ ] Implementation completed
* [ ] Refactoring completed
* [ ] Integration verified
* [ ] API documented
* [ ] Error handling considered
* [ ] Security considered
* [ ] Observability considered
* [ ] CI passes
* [ ] Documentation updated

---

# 22. Project Success Criteria

The project should demonstrate:

### Architecture

* Clear service boundaries
* Independent data ownership
* Intentional REST/event communication
* Documented architectural decisions

### Testing

* TDD
* Unit tests
* Integration tests

### Distributed Systems

* Kafka
* Event-driven communication
* Idempotency
* Event versioning
* Failure handling
* Eventual consistency

### Production Practices

* Docker
* CI/CD
* Security
* Logging
* Metrics
* Distributed tracing
* Health checks

### Engineering Judgment

For every major decision, be able to answer:

> **Why was this approach chosen, and what are its trade-offs?**

---

# 23. Guiding Principles

1. **Keep the scope small enough to finish.**
2. **Use microservices only where boundaries make sense.**
3. **Prefer simplicity to unnecessary abstraction.**
4. **Use TDD for business logic.**
5. **Use REST and Kafka intentionally.**
6. **Each service owns its data.**
7. **Design for failure where it matters.**
8. **Use Copilot to accelerate implementation, not decision-making.**
9. **Document important trade-offs.**
10. **Build a complete system before adding complexity.**