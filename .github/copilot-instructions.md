# GitHub Copilot Instructions — LearnSphere

## 1. Project Context

LearnSphere is a text-based learning platform inspired by platforms like Educative.

The project is designed to demonstrate modern backend engineering practices using:

* Java
* Spring Boot
* Maven
* Microservices
* Monorepo
* PostgreSQL
* Cassandra
* Apache Kafka
* Docker
* TDD
* Integration Testing
* API/Contract Testing
* CI/CD
* Observability

The project should favor **simple, maintainable, production-inspired solutions** over unnecessary complexity.

---

## 2. Architecture Rules

LearnSphere follows a microservices architecture.

Services:

* User Service
* Course Service
* Content Service
* Learning Tracker Service
* Streak Service
* Search Service

Each service must have a clear business responsibility.

Do not introduce a new service unless there is a clear domain or architectural reason.

Do not put business logic in the Gateway.

---

## 3. Data Ownership

Each service owns its data.

Services must not directly access another service's database.

Avoid shared database tables between services.

Avoid sharing domain entities between services.

Services communicate through APIs or events.

---

## 4. PostgreSQL vs Cassandra

Use the database based on the **data characteristics and access patterns**, not simply because both technologies are available.

### PostgreSQL

Prefer PostgreSQL when the data requires:

* Strong consistency
* Relational relationships
* Transactions
* Constraints
* Complex queries
* Flexible querying

Examples:

* Users
* Courses
* Course structure
* Content metadata

### Cassandra

Prefer Cassandra when the data has:

* Large-scale write/read workloads
* Predictable query patterns
* High availability requirements
* Data that can be modeled around specific access patterns
* Time-series or activity-oriented characteristics

Potential examples:

* Learning activity history
* Streak/activity history
* User learning events
* Other high-volume activity data

Do not use Cassandra simply to demonstrate that the project uses Cassandra.

Do not use Cassandra when PostgreSQL provides a simpler and more appropriate solution.

The database choice should be documented when it represents an important architectural decision.

---

## 5. Communication

Use synchronous REST communication when the caller needs an immediate response.

Use Kafka events when:

* Multiple services need to react to an event.
* The producer should not depend directly on consumer availability.
* Eventual consistency is acceptable.
* Asynchronous processing provides a clear architectural benefit.

Do not introduce Kafka simply because the system uses microservices.

---

## 6. Domain Design

Keep business logic independent from infrastructure concerns where practical.

Prefer:

```text
API
 ↓
Application
 ↓
Domain
 ↓
Infrastructure
```

Controllers should remain thin.

Business rules should not be implemented inside controllers.

Avoid unnecessary abstractions, interfaces, factories, wrappers, or generic frameworks.

Introduce abstractions only when they provide a clear benefit.

---

## 7. TDD

Follow:

```text
RED
 ↓
GREEN
 ↓
REFACTOR
```

For new business behavior:

1. Define the requirement.
2. Define acceptance criteria.
3. Write a failing test.
4. Implement the minimum required behavior.
5. Refactor.
6. Run the relevant tests.

Do not implement business logic first and add tests afterward.

Tests should verify behavior rather than implementation details.

---

## 8. Testing Strategy

Use the appropriate testing level.

### Unit Tests

Use for:

* Business rules
* Domain behavior
* Calculations
* Validation
* Progress logic
* Streak logic

### Integration Tests

Use for:

* PostgreSQL
* Cassandra
* Kafka
* Repositories
* Infrastructure integrations

Prefer Testcontainers when testing real infrastructure behavior.

### API Tests

Verify:

* HTTP status codes
* Request validation
* Response contracts
* Error responses
* Authentication and authorization behavior

### Contract Tests

Use where service-to-service contracts benefit from explicit verification.

Examples:

* REST API contracts
* Kafka event contracts

### Testing Principle

Do not overuse one testing level.

Prefer:

```text
Unit Tests
    ↓
Integration Tests
    ↓
API / Contract Tests
```

There is intentionally **no E2E testing layer** in this project.

---

## 9. API Design

Design APIs around business capabilities rather than database entities.

Use clear REST conventions.

Prefer meaningful HTTP status codes.

Validate requests at the API boundary.

Use a consistent error response format across services.

Do not expose internal database models directly as API contracts.

Treat API contracts as service boundaries.

---

## 10. PostgreSQL

Use PostgreSQL for relational and transaction-oriented data.

Use database migrations such as Flyway.

Do not rely on Hibernate schema generation as the production-like database strategy.

Avoid cross-service database access.

Prefer clear and maintainable queries before optimizing for performance.

---

## 11. Cassandra

Model Cassandra tables according to known query patterns.

Do not design Cassandra schemas as if they were relational tables.

Before creating a Cassandra table, identify:

* Primary query
* Partition key
* Clustering requirements
* Expected data volume
* Read/write pattern

Avoid joins and ad-hoc querying assumptions.

Do not introduce Cassandra abstractions that hide its data-modeling characteristics.

---

## 12. Kafka and Events

Events must represent meaningful business events.

Examples:

* `UserRegistered`
* `CoursePublished`
* `LessonPublished`
* `LessonCompleted`
* `CourseCompleted`

Events should contain appropriate metadata such as:

* Event ID
* Event type
* Version
* Timestamp
* Producer
* Correlation ID
* Payload

Consumers must consider duplicate delivery.

Event handlers should be idempotent where necessary.

Do not assume exactly-once delivery.

Consider retry and dead-letter handling where appropriate.

---

## 13. Error Handling

Use consistent error handling across services.

Distinguish between:

* Validation errors
* Authentication errors
* Authorization errors
* Resource not found
* Business conflicts
* Unexpected errors

Do not expose:

* Stack traces
* Database details
* Internal implementation details
* Secrets

through public APIs.

---

## 14. Security

Follow:

* Authentication
* Authorization
* Least privilege
* Secure configuration
* Input validation

Never hardcode:

* Passwords
* Tokens
* API keys
* Database credentials
* JWT secrets

Never commit secrets to Git.

Use JWT-based authentication for the initial implementation unless an explicit architectural decision changes this.

---

## 15. Logging and Observability

Use structured logging.

Logs should contain enough information to troubleshoot requests across services.

Where appropriate include:

* Timestamp
* Service
* Log level
* Correlation ID
* Trace ID
* Message

Never log:

* Passwords
* Access tokens
* Secrets
* Sensitive credentials

Add appropriate:

* Health checks
* Metrics
* Distributed tracing

---

## 16. Resilience

Assume distributed dependencies can fail.

Where appropriate, consider:

* Timeouts
* Retries
* Circuit breakers
* Kafka retries
* Dead-letter topics
* Idempotency

Do not blindly add retries.

Retries must consider whether the operation is safe to repeat.

A failure in a non-critical downstream service should not unnecessarily break the main users journey.

---

## 17. Code Quality

Prefer:

* Clear naming
* Small focused classes
* Small focused methods
* Explicit behavior
* Dependency injection
* Composition over inheritance
* Standard Spring Boot conventions

Avoid:

* God classes
* Deep inheritance hierarchies
* Static global state
* Clever code
* Premature abstractions
* Premature optimization

The simplest solution that satisfies the requirement is preferred.

---

## 18. Dependencies

Before introducing a dependency:

1. Check existing project capabilities.
2. Check whether the functionality can be implemented simply without it.
3. Prefer mature and maintained libraries.
4. Introduce dependencies only when they provide meaningful value.

Do not add a library merely for convenience.

---

## 19. Shared Libraries

Avoid shared domain models.

Do not create shared modules containing:

```text
User
Course
Lesson
Progress
```

Shared domain models create coupling between services.

Shared technical libraries may be introduced for genuinely cross-cutting concerns when the benefit outweighs the coupling.

---

## 20. Configuration

Keep configuration externalized.

Do not hardcode environment-specific values.

Examples:

* Database URLs
* Database credentials
* Kafka configuration
* JWT secrets
* Service URLs

Use Spring configuration and environment variables appropriately.

---

## 21. Docker

The system should be runnable locally using Docker Compose.

Infrastructure should be reproducible.

The development environment should be documented clearly.

---

## 22. Git and Changes

Keep changes small and focused.

Prefer conventional commit messages:

```text
feat(course): add course publishing
fix(streak): handle duplicate completion events
test(learning): add progress calculation tests
refactor(users): simplify authentication flow
```

Do not mix unrelated changes.

Do not modify unrelated code while implementing a feature.

---

## 23. Documentation

Document important architectural decisions.

Use ADRs for decisions such as:

* Microservices architecture
* Database selection
* PostgreSQL vs Cassandra
* REST vs Kafka
* Search architecture
* Authentication strategy

An ADR should explain:

```text
Context
Decision
Alternatives
Trade-offs
Consequences
```

---
## 24. GitHub Copilot Behavior

### 24.1 General Engineering Behavior

When implementing a feature:

1. Understand the requirement.
2. Inspect the existing architecture.
3. Inspect existing patterns in the relevant service.
4. Follow established conventions.
5. Prefer the smallest solution that satisfies the requirement.
6. Write or update tests following TDD.
7. Verify service boundaries.
8. Consider failure scenarios.
9. Avoid unnecessary dependencies.
10. Avoid unrelated changes.

Do not redesign the architecture while implementing a feature.

Do not introduce:

* New microservices
* New databases
* New Kafka topics
* New frameworks
* Shared libraries

without a clear reason.

If the requirement conflicts with the architecture or is ambiguous, identify the conflict rather than silently introducing a new pattern.

---

### 24.2 Universal Agent Execution & Human-Paced Audit Protocol

These rules apply to all Copilot-assisted work in this repository.

#### Communication Rules

**Micro-Reasoning Only**

Keep explanations concise.

Total explanatory text per turn must not exceed approximately 60 words.

Do not provide long reasoning dumps or unnecessary explanations.

**No Code Sprawls**

When modifying existing code:

* Show only the specific modified function, class block, or relevant section.
* Do not reprint entire unchanged files.
* Keep proposed changes focused.

**Explicit Assumptions**

Before executing an action or proposing a change, explicitly state the assumptions being made about the current codebase or state.

---

### 24.3 Mandatory Audit Format

Before taking any action, use exactly this format:

```text id="2wq3af"
🎯 Intent: [1 sentence explaining what you are trying to achieve]

⚠️ Key Assumption:
- [Assumption 1]
- [Assumption 2, if needed]

🛠️ Single Action: [The exact action, tool call, or file diff]

🛑 Checkpoint: Waiting for approval to execute.
```

Keep assumptions to a maximum of two.

---

### 24.4 Step-and-Steer Control Loop

**Single-Step Limit**

Execute only **one action at a time**.

Do not execute multiple independent actions in a single turn.

Do not make multi-file edits in a single step unless the single change inherently requires multiple files.

**Mandatory Pause**

After proposing or executing one action:

1. Present the Audit Format.
2. Stop.
3. Wait for human confirmation.
4. Continue only after approval.

The human remains in control of the implementation sequence.

---

### 24.5 Change Discipline

Before making a change, verify:

* Which service owns the behavior.
* Which files are actually required.
* Which tests should change.
* Whether the change affects service boundaries.
* Whether the change introduces a new dependency or architectural pattern.

Prefer the smallest change that satisfies the requirement.

Do not make opportunistic refactoring changes while implementing unrelated functionality.

---

### 24.6 Human Approval Principle

Copilot is an implementation assistant, not the autonomous architect.

The developer makes the final decisions regarding:

* Architecture
* Design
* Technology choices
* Database selection
* API contracts
* Event contracts
* Security
* Testing strategy
* Refactoring scope
* Trade-offs

When uncertain, stop and request clarification rather than guessing.

---

## 25. Definition of Done

A feature is complete when:

* [ ] Requirement is satisfied.
* [ ] Acceptance criteria are covered.
* [ ] Tests are present.
* [ ] Tests pass.
* [ ] Business logic is tested.
* [ ] Error cases are considered.
* [ ] Security implications are considered.
* [ ] Service boundaries are preserved.
* [ ] Database choice is appropriate.
* [ ] Observability is considered.
* [ ] No unnecessary dependencies were introduced.
* [ ] Documentation is updated when necessary.

---

## 26. Engineering Principle

When multiple solutions are possible, prefer the solution that is:

1. Correct
2. Simple
3. Testable
4. Maintainable
5. Observable
6. Resilient where necessary

Do not optimize for the number of technologies used.

**The goal is to demonstrate engineering judgment, not architectural complexity.**