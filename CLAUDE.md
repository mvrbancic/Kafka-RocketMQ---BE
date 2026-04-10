# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=ClassName

# Start local infrastructure (Kafka, RocketMQ, etc.)
docker compose up -d
```

## Architecture

**Settlement Service** is a Spring Boot 4.0.5 microservice (Java 21) for processing bet settlements using event-driven architecture.

### Key Components

- **REST API** — Spring Web MVC on port 8080
- **Database** — H2 in-memory via Spring Data JPA/Hibernate (development/test only)
- **Event Streaming** — Dual message queue setup:
  - **Kafka** — Consumes from `event-outcomes` topic (Confluent 7.6.0)
  - **RocketMQ 5.1.4** — Alternative/supplementary messaging for bet settlement events
- **Lombok** — Used throughout to reduce POJO boilerplate; annotate models with `@Data`, `@Builder`, etc.

### Configuration

Environment variables are loaded from a `.env` file (see `.env.example` as a template). Key variables:
- `SERVER_PORT` — defaults to 8080
- `KAFKA_BOOTSTRAP_SERVERS`, `KAFKA_TOPIC_EVENT_OUTCOMES`, `KAFKA_CONSUMER_GROUP`
- `ROCKETMQ_NAME_SERVER`, `ROCKETMQ_TOPIC_*`, producer/consumer group names
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_DIALECT` — H2 connection

`application.yaml` reads these variables; keep configuration externalized there rather than hardcoded.

### Local Development Stack

`docker-compose.yml` provides the full local infrastructure: Zookeeper, Kafka + Kafka-UI, RocketMQ NameServer + Broker + Dashboard. Start with `docker compose up -d` before running the service locally.

### 1. Plan Mode Default
- Enter plan mode for ANY not-trivial task (3+ steps or architectural decisions)
- Use plan mode for verification steps, not just building
- Write detailed specs upfront to reduce ambiguity

### 2. Self-Improvement Loop
- After ANY correction from the user: update `tasks/lessons.md` with the pattern
- Write rules for yourself that prevent the same mistake
- Ruthlessly iterate on these lessons until the mistake rate drops
- Review lessons at session start for a project

### 3. Verification Before Done
- Never mark a task complete without proving it works
- Diff behavior between main and your changes when relevant
- Ask yourself: "Would a staff engineer approve this?"
- Run tests, check logs, demonstrate correctness

### 4. Demand Elegance (Balanced)
- For non-trivial changes: pause and ask "is there a more elegant way?"
- If a fix feels hacky: "Knowing everything I know now, implement the elegant solution"
- Skip this for simple, obvious fixes. Don't overengineer
- Challenge your own work before presenting it

## Core Principles
- **Simplicity First**: Make every change as simple as possible. Impact minimal code
- **No Laziness**: Find root causes. No temporary fixes. Senior developer standards

## Project General Instructions

- Always use the latest versions of dependencies.
- Always write Java code as the Spring Boot application.
- Always use Maven for dependency management.
- Always create test cases for the generated code both positive and negative.
- Always generate the CircleCI pipeline in the .circleci directory to verify the code.
- Minimize the amount of code generated.
- The Maven artifact name must be the same as the parent directory name.
- Use semantic versioning for the Maven project. Each time you generate a new version, bump the PATCH section of the version number.
- Use `pl.piomin.services` as the group ID for the Maven project and base Java package.
- Do not use the Lombok library.
- Generate the Docker Compose file to run all components used by the application.
- Update README.md each time you generate a new version.