# Partner Integration Service

Backend pet project built with **Java 21** and **Spring Boot 3**, modeling a banking partner integration platform (partner adapters, unified cards & transactions API, distributed Redis caching, Resilience4j Circuit Breaker, Apache Kafka event pipeline with retry/DLQ, transactional money transfers, and stateful BFF OAuth2 sessions).

## Tech Stack

- **Language & Framework:** Java 21, Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Cache, Spring Kafka
- **Database & Migrations:** PostgreSQL 16, Liquibase
- **Caching & Sessions:** Redis 7 (JSON serialization, TTL, `@CacheEvict`, BFF OAuth2 session store)
- **Messaging:** Apache Kafka 3.8 (KRaft mode, multi-partition ordering by `cus`, `@RetryableTopic`, DLQ)
- **Resilience & Observability:** Resilience4j Circuit Breaker (`CLOSED` / `OPEN` / `HALF_OPEN`), Spring Boot Actuator
- **Testing:** JUnit 5, Mockito
- **Infrastructure:** Docker Compose

## Architecture Overview

```text
Partner / Browser
  ├── /auth/*          ──► BFF OAuth2 Session (JWT stored in Redis, HttpOnly+Secure cookie)
  ├── /orders/*        ──► Partner Adapter (PostgreSQL + Liquibase B-Tree indexes)
  ├── /cards/*         ──► Cards API (DTO masking + Redis TTL/CacheEvict + CircuitBreaker)
  ├── /transactions/*  ──► Transaction History (Offset Pageable + Keyset pagination)
  ├── /kafka/*         ──► Transaction Observer -> Partner Bonuses (Idempotency + Retry + DLQ) + Audit
  └── /transfers/*     ──► Transactional Transfers (Pessimistic FOR UPDATE, @Version, Anti-Fraud outside TX)
```

## Key Engineering Highlights

1. **PostgreSQL Query Optimization (Liquibase):**
   - Seeded 1,000,000 partner orders in `card_orders` to benchmark `Seq Scan` (~40-55 ms) vs B-Tree `Index Scan` (~0.1-0.5 ms) via `EXPLAIN ANALYZE`.
   - Added dedicated Liquibase migrations (`003`, `004`) for `external_id` and `order_id` lookups.
2. **Distributed Redis Caching & Invalidation (`cards-api`):**
   - Maps verbose Core Banking responses into lightweight `CardDto` records with masked PAN (`**** 1234`).
   - Caches cards in Redis with 5-minute TTL (`@Cacheable` with `unless = "#result.isEmpty()"`) and invalidates via `@CacheEvict` on card closure.
3. **Fault Tolerance (`Resilience4j`):**
   - Wraps Core Banking calls in `@CircuitBreaker` with fallback method and live state monitoring via `/actuator/circuitbreakers`.
4. **Pagination Strategies:**
   - Implements both classic `Pageable` (`LIMIT/OFFSET` + `Page` metadata) and high-throughput **Keyset pagination** (`WHERE cus = ? AND id < ? ORDER BY id DESC`) backed by composite index `(cus, id DESC)`.
5. **Event-Driven Pipeline (`Apache Kafka`):**
   - `TransactionObserver` consumes `bank-transactions` (keyed by `cus` across 3 partitions), filters purchases >= 500 RUB, publishes to `partner-bonuses` and `audit-events`.
   - `PromoEmailConsumer` enforces idempotency by `eventId` and uses `@RetryableTopic` (3 attempts) with automatic routing to `partner-bonuses-dlq`.
6. **Transactional Integrity & Concurrency (`transfers`):**
   - Demonstrates all 3 classic `@Transactional` pitfalls and fixes: Spring Proxy self-invocation separation (`TransferExecutor`), keeping external HTTP calls (`FraudCheckClient`) outside transactions to protect the `HikariCP` pool, and preventing race conditions / deadlocks via sorted `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) and optimistic locking (`@Version`).
7. **Web Security (BFF OAuth2 Flow):**
   - Exchanges OAuth2 code for a JWT, stores the JWT server-side in Redis with TTL, and issues only an opaque `SESSION_ID` cookie with `HttpOnly`, `Secure`, and `SameSite=Lax`.

## Quick Start

### 1. Start Infrastructure (PostgreSQL, Redis, Kafka)
```bash
docker compose up -d
```

### 2. Run the Application
```bash
mvn spring-boot:run
```
*(Or run `PartnerBankApplication` directly from IntelliJ IDEA.)*

### 3. Run Unit Tests (no Docker required)
```bash
mvn test
```

## Main Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/orders?externalId=ym-777777` | Find partner orders by `external_id` (indexed) |
| `GET` | `/orders/by-order?orderId=order-777777` | Find partner orders by `order_id` (indexed) |
| `GET` | `/cards?cus=777777` | Fetch masked cards (Redis cached + Circuit Breaker) |
| `POST` | `/cards/close?cus=777777&cardId=card-1` | Close card and evict Redis cache |
| `POST` | `/cards/core/fail?down=true` | Toggle simulated Core Bank outage |
| `GET` | `/actuator/circuitbreakers` | Inspect live Circuit Breaker state |
| `GET` | `/transactions?cus=777777&page=0&size=5` | Offset-based transaction history |
| `GET` | `/transactions/feed?cus=777777&size=5` | Keyset-paginated transaction feed |
| `GET` | `/transactions/{id}` | Transaction details (`404` if missing) |
| `POST` | `/kafka/purchase?cus=777777&merchant=RZD&amount=1000` | Publish card purchase event to Kafka |
| `POST` | `/kafka/email/fail?down=true` | Simulate mail outage to test Retry + DLQ |
| `POST` | `/transfers/send?fromId=1&toId=2&amount=100` | Safe money transfer (anti-fraud outside TX + `FOR UPDATE`) |
| `POST` | `/transfers/race-test?mode=pessimistic` | Concurrent 2-thread withdrawal test (`pessimistic` / `optimistic`) |
| `POST` | `/auth/callback?code=alfa-123` | Issue `HttpOnly` + `Secure` session cookie (JWT saved in Redis) |
| `GET` | `/auth/me` | Resolve hidden JWT from Redis using `SESSION_ID` cookie |
