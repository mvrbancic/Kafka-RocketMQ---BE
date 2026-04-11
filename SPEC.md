# Technical Specification — Sports Betting Settlement Trigger Service

## Context

A home assignment for Sporty Group that implements an end-to-end sports betting settlement pipeline
using Kafka (event ingestion) and RocketMQ (settlement dispatch). The goal is to demonstrate
event-driven architecture, OO modelling, and clean Java code.

The full flow:
```
REST API → Kafka (event-outcomes) → BetMatcher → RocketMQ (bet-settlements) → BetSettler → DB
```

---

## Decisions / Constraints

| Decision | Choice |
|----------|--------|
| Package / groupId | `com.betstream` / `com.betstream.settlementservice` (existing scaffold) |
| Lombok | Kept (already in pom.xml) |
| DB | H2 in-memory, JPA/Hibernate |
| ID types | `Long` auto-increment for `betId`; plain `Long` for all reference IDs |
| Bet creation | No REST endpoint — 100 pre-seeded bets via `@PostConstruct` DataSeeder |
| Bet matching | All PENDING bets for matching `eventId` → forwarded to RocketMQ |
| Settlement | RocketMQ consumer compares `bet.eventWinnerId` vs `outcome.eventWinnerId` → WON or LOST |
| Messaging DTOs | Dedicated domain event DTOs on Kafka and RocketMQ (no raw entities on the wire) |
| RocketMQ | Real integration (not mocked) — infrastructure is already in `docker-compose.yml` |

---

## Data Model

### Entity: `Bet`
```
betId         Long       PK, auto-increment
userId        Long       reference ID
eventId       Long       reference ID (used for matching)
eventMarketId Long       reference ID
eventWinnerId Long       the winner this bet predicts
betAmount     BigDecimal
status        BetStatus  enum: PENDING | WON | LOST
```

### Enum: `BetStatus`
```
PENDING, WON, LOST
```

---

## Domain Event DTOs

### `EventOutcomeMessage` — travels over Kafka
```
eventId       Long     (@NotNull)
eventName     String   (@NotBlank)
eventWinnerId Long     (@NotNull)
```

### `BetSettlementMessage` — travels over RocketMQ
```
betId          Long
userId         Long
eventId        Long
eventMarketId  Long
betWinnerId    Long    (the bet's predicted winner)
eventWinnerId  Long    (the actual winner from the outcome)
betAmount      BigDecimal
```

> `BetSettlementMessage` is built by the Kafka consumer — the `Bet` JPA entity is never exposed on the wire.

---

## Seed Data

`DataSeeder` (`@Component`, `@PostConstruct`) inserts 100 bets at startup:

- 5 events (`eventId` 1–5), 20 bets each
- 10 users (`userId` 1–10), 2 bets per user per event
- 3 markets per event (`eventMarketId` 1–3, cycling)
- `eventWinnerId` alternates between 1 and 2 (two possible winners per event)
- `betAmount` cycles between 10, 25, 50, 75, 100
- All start as `PENDING`

For any `eventId` you POST an outcome for, there will always be 20 bets to settle (10 will WIN, 10 will LOSE).

---

## Components

### 1. REST Layer

**`EventOutcomeController`** — `POST /api/events/outcomes`
- Accepts `EventOutcomeMessage` with `@Valid`
- Calls `EventOutcomeProducer.publish(message)`
- Returns `202 Accepted`

### 2. Kafka Producer

**`EventOutcomeProducer`**
- Uses `KafkaTemplate<String, EventOutcomeMessage>`
- Sends to topic `event-outcomes` (key = `eventId.toString()`)

### 3. Kafka Consumer

**`EventOutcomeConsumer`**
- `@KafkaListener(topics = "event-outcomes")`
- Calls `BetMatchingService.findPendingBets(eventId, eventWinnerId)` → list of `BetSettlementMessage`
- For each, calls `BetSettlementProducer.publish(message)`

### 4. Service

**`BetMatchingService`**
- `findPendingBets(Long eventId, Long eventWinnerId)` — queries `BetRepository` for all bets with `eventId` and `status = PENDING`
- Maps each `Bet` → `BetSettlementMessage` (carries both `betWinnerId` from the bet and `eventWinnerId` from the outcome)

### 5. Repository

**`BetRepository`** — `JpaRepository<Bet, Long>`
- Custom query: `findByEventIdAndStatus(Long eventId, BetStatus status)`

### 6. RocketMQ Producer

**`BetSettlementProducer`**
- Uses `RocketMQTemplate`
- Sends to topic `bet-settlements`

### 7. RocketMQ Consumer

**`BetSettlementConsumer`**
- `@RocketMQMessageListener(topic = "bet-settlements", ...)`
- Compares `message.getBetWinnerId()` vs `message.getEventWinnerId()`
- Updates `Bet.status` to `WON` or `LOST` via `BetRepository.save(...)`
- Logs outcome per bet

---

## Package Structure

```
com.betstream.settlementservice/
├── SettlementServiceApplication.java
├── controller/
│   └── EventOutcomeController.java
├── kafka/
│   ├── EventOutcomeProducer.java
│   └── EventOutcomeConsumer.java
├── rocketmq/
│   ├── BetSettlementProducer.java
│   └── BetSettlementConsumer.java
├── service/
│   └── BetMatchingService.java
├── repository/
│   └── BetRepository.java
├── model/
│   ├── Bet.java
│   └── BetStatus.java
├── dto/
│   ├── EventOutcomeMessage.java
│   └── BetSettlementMessage.java
└── seed/
    └── DataSeeder.java
```

---

## Configuration (`application.yaml` additions)

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: ${DB_DRIVER}
  jpa:
    database-platform: ${DB_PLATFORM}
    hibernate:
      ddl-auto: create-drop
  h2:
    console:
      enabled: true
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS}
    consumer:
      group-id: ${KAFKA_CONSUMER_GROUP_ID}
      auto-offset-reset: earliest
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      properties:
        spring.json.trusted.packages: "*"
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer

rocketmq:
  name-server: ${ROCKETMQ_NAME_SERVER}
  producer:
    group: ${ROCKETMQ_PRODUCER_GROUP}
```

---

## Tests

### Unit Tests

| Test class | Covers |
|------------|--------|
| `EventOutcomeControllerTest` | Valid POST → 202; missing fields → 400 |
| `EventOutcomeConsumerTest` | Message consumed → BetMatchingService called → producer called per bet |
| `BetMatchingServiceTest` | Finds PENDING bets by eventId; maps correctly to BetSettlementMessage |
| `BetSettlementConsumerTest` | betWinnerId == eventWinnerId → WON; betWinnerId != eventWinnerId → LOST |

All unit tests use Mockito — no real Kafka, RocketMQ, or DB required.

### Integration Tests

| Test class | Covers |
|------------|--------|
| `SettlementServiceApplicationTests` | Spring context loads (existing) |

---

## CircleCI Pipeline

`.circleci/config.yml` — single job:
1. Checkout source
2. Cache Maven `~/.m2` dependencies
3. `./mvnw test`

---

## Files to Create / Modify

| File | Action |
|------|--------|
| `src/main/resources/application.yaml` | Extend with DB, Kafka, RocketMQ config |
| `src/main/java/.../model/Bet.java` | Create |
| `src/main/java/.../model/BetStatus.java` | Create |
| `src/main/java/.../dto/EventOutcomeMessage.java` | Create |
| `src/main/java/.../dto/BetSettlementMessage.java` | Create |
| `src/main/java/.../repository/BetRepository.java` | Create |
| `src/main/java/.../seed/DataSeeder.java` | Create |
| `src/main/java/.../service/BetMatchingService.java` | Create |
| `src/main/java/.../controller/EventOutcomeController.java` | Create |
| `src/main/java/.../kafka/EventOutcomeProducer.java` | Create |
| `src/main/java/.../kafka/EventOutcomeConsumer.java` | Create |
| `src/main/java/.../rocketmq/BetSettlementProducer.java` | Create |
| `src/main/java/.../rocketmq/BetSettlementConsumer.java` | Create |
| `src/test/java/.../EventOutcomeControllerTest.java` | Create |
| `src/test/java/.../EventOutcomeConsumerTest.java` | Create |
| `src/test/java/.../BetMatchingServiceTest.java` | Create |
| `src/test/java/.../BetSettlementConsumerTest.java` | Create |
| `.circleci/config.yml` | Create |
| `README.md` | Create (run guide + test scenarios using seeded bet IDs) |
| `pom.xml` | Bump PATCH version |

---

## End-to-End Verification

1. `docker compose up -d` — start Kafka + RocketMQ
2. `./mvnw spring-boot:run` — app starts, 100 bets seeded (all PENDING)
3. `POST /api/events/outcomes` with body:
   ```json
   { "eventId": 1, "eventName": "Team A vs Team B", "eventWinnerId": 1 }
   ```
4. Check Kafka-UI (`http://localhost:8090`) — message on `event-outcomes`
5. Check logs — Kafka consumer found 20 PENDING bets for event 1, sent to RocketMQ
6. Check RocketMQ Dashboard (`http://localhost:8091`) — messages on `bet-settlements`
7. Check logs — RocketMQ consumer updated each bet to WON or LOST
8. Verify in H2 Console (`http://localhost:8080/h2-console`):
   ```sql
   SELECT * FROM BET WHERE EVENT_ID = 1;
   ```
   - Bets with `EVENT_WINNER_ID = 1` → status `WON`
   - Bets with `EVENT_WINNER_ID = 2` → status `LOST`
9. `./mvnw test` — all unit tests pass
