# Settlement Service

A Spring Boot microservice implementing an end-to-end sports betting settlement pipeline using Kafka (event ingestion) and RocketMQ (settlement dispatch).

**Version:** 0.0.2-SNAPSHOT

## Architecture

```
REST API → Kafka (event-outcomes) → EventOutcomeConsumer → BetMatchingService
        → RocketMQ (bet-settlements) → BetSettlementConsumer → DB
```

## Prerequisites

- Java 21
- Docker & Docker Compose

## Running Locally

### 1. Start infrastructure

```bash
docker compose up -d
```

This starts Kafka, RocketMQ, and their management UIs:
- **Kafka UI**: http://localhost:8090
- **RocketMQ Dashboard**: http://localhost:8091

### 2. Configure environment

Copy `.env.example` to `.env` (already done) and verify the defaults are correct.

### 3. Start the service

```bash
./mvnw spring-boot:run
```

On startup, 100 bets are seeded automatically (5 events × 20 bets each, all PENDING).

### 4. H2 Console

Access the in-memory database at http://localhost:8080/h2-console:
- **JDBC URL**: `jdbc:h2:mem:betdb`
- **Username**: `sa`
- **Password**: `password`

## Running Tests

```bash
./mvnw test
```

## Triggering a Settlement

### Option A — HTTP Client (IntelliJ / VS Code REST Client)

Open `http/settlement.http` and run any request directly from your IDE.
The file contains pre-built requests for all 5 events and a validation-error example.

### Option B — cURL

Send an event outcome via the REST API:

```bash
curl -X POST http://localhost:8080/api/events/outcomes \
  -H "Content-Type: application/json" \
  -d '{"eventId": 1, "eventName": "Team A vs Team B", "eventWinnerId": 1}'
```

This triggers the full pipeline:
1. Message published to Kafka `event-outcomes` topic
2. Kafka consumer finds 20 PENDING bets for `eventId=1`
3. 20 `BetSettlementMessage` messages published to RocketMQ `bet-settlements`
4. RocketMQ consumer settles each bet: bets with `eventWinnerId=1` → **WON**, others → **LOST**

## Verifying Results

After posting an outcome for `eventId=1`, query the H2 console:

```sql
SELECT * FROM BET WHERE EVENT_ID = 1;
```

Expected results:
- Bets with `EVENT_WINNER_ID = 1` (betIds: 1,3,5,7,9,11,13,15,17,19) → status `WON`
- Bets with `EVENT_WINNER_ID = 2` (betIds: 2,4,6,8,10,12,14,16,18,20) → status `LOST`

You can settle all 5 events by posting outcomes for `eventId` 1–5:

```bash
for i in 1 2 3 4 5; do
  curl -s -X POST http://localhost:8080/api/events/outcomes \
    -H "Content-Type: application/json" \
    -d "{\"eventId\": $i, \"eventName\": \"Event $i\", \"eventWinnerId\": 1}"
done
```

## Seeded Bet Data

| eventId | bets | users | eventWinnerId distribution |
|---------|------|-------|---------------------------|
| 1       | 20   | 1–10  | 10× winner=1, 10× winner=2 |
| 2       | 20   | 1–10  | 10× winner=1, 10× winner=2 |
| 3       | 20   | 1–10  | 10× winner=1, 10× winner=2 |
| 4       | 20   | 1–10  | 10× winner=1, 10× winner=2 |
| 5       | 20   | 1–10  | 10× winner=1, 10× winner=2 |
