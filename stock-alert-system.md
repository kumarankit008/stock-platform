# Stock Alert + News Aggregation System
## Guided Learning Project Spec

> This is a guided, learn-as-you-build microservices project.
> The builder is new to most of these technologies.
> Teach every concept before introducing code. Go one step at a time.
> Wait for confirmation at each step before moving to the next.

---

## Project Goal

Build a production-style backend platform where users can:
- Register and log in
- Add stocks to a personal watchlist
- Set price alerts (e.g. "notify me when AAPL crosses ₹180")
- Receive notifications with related news when an alert fires

---

## Current Progress

- [x] PostgreSQL running via Docker on port 5432
- [x] `user-service` Spring Boot project created and running on port 8081
- [x] `application.yml` configured with DB connection + JWT config
- [ ] JWT dependency added to pom.xml
- [ ] Folder structure created
- [ ] Entity, Repository, Service, Controller code written
- [ ] Auth endpoints working (/auth/register, /auth/login)

---

## Architecture

### Services

| Service | Port | Responsibility |
|---|---|---|
| `user-service` | 8081 | Auth (JWT), user data |
| `watchlist-service` | 8082 | Add/remove stocks per user |
| `alert-service` | 8083 | Store alerts, evaluate conditions |
| `price-service` | 8084 | Poll stock prices, cache in Redis, publish Kafka events |
| `news-service` | 8085 | Fetch + store news articles per symbol |
| `notification-service` | 8086 | Consume alert events, fetch news, send notification |
| `api-gateway` | 8080 | Single entry point, JWT validation, routing |

### Data Flow

```
price-service (polls every 60s)
    → publishes to Kafka topic: price-updated { symbol, price }
        → alert-service consumes
            → checks conditions for all active alerts on that symbol
                → if condition met → publishes to Kafka topic: alert-triggered { userId, symbol, price }
                    → notification-service consumes
                        → calls news-service REST API for top 3 headlines
                            → logs / emails notification to user
```

### Client Flow

```
Client → api-gateway:8080 → routes to → service:808x
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 4.x, Java 25 |
| Relational DB | PostgreSQL 15 (Docker) |
| Document DB | MongoDB 7 (Docker) |
| Cache | Redis 7 (Docker) |
| Messaging | Apache Kafka (Docker) |
| API Gateway | Spring Cloud Gateway |
| Auth | Spring Security + JWT (jjwt 0.11.5) |
| Docs | Springdoc OpenAPI (Swagger UI) |
| Container | Docker + docker-compose |

---

## Database Split

### PostgreSQL
- `users` table — id, email, passwordHash, name, createdAt
- `watchlist` table — id, userId, symbol, addedAt
- `alerts` table — id, userId, symbol, conditionType (ABOVE/BELOW), threshold, active, createdAt

### MongoDB
- `news_articles` collection — symbol, headline, url, source, publishedAt (TTL index: auto-delete after 24h)

### Redis
- `price:{symbol}` → latest price string, TTL 90s
- `news:{symbol}` → serialized JSON list of articles, TTL 10min

---

## Kafka Topics

| Topic | Producer | Consumer | Payload |
|---|---|---|---|
| `price-updated` | price-service | alert-service | `{ symbol, price, timestamp }` |
| `alert-triggered` | alert-service | notification-service | `{ userId, symbol, conditionType, actualPrice }` |

---

## API Endpoints

| Method | Path | Service | Auth |
|---|---|---|---|
| POST | `/auth/register` | user-service | No |
| POST | `/auth/login` | user-service | No |
| GET | `/watchlist` | watchlist-service | JWT |
| POST | `/watchlist` | watchlist-service | JWT |
| DELETE | `/watchlist/{symbol}` | watchlist-service | JWT |
| GET | `/alerts` | alert-service | JWT |
| POST | `/alerts` | alert-service | JWT |
| DELETE | `/alerts/{id}` | alert-service | JWT |
| GET | `/prices/{symbol}` | price-service | JWT |
| GET | `/news/{symbol}` | news-service | JWT |

---

## 7-Day Build Plan

### Day 1–2 — Foundation (user-service, watchlist-service, alert-service)
**Concepts to teach:** Spring Boot basics, @Entity + JPA, PostgreSQL, JWT, Spring Security, BCrypt

Tasks:
1. Add JWT dependency to pom.xml (jjwt 0.11.5)
2. Create folder structure: config/, controller/, dto/, entity/, repository/, service/, util/
3. Create `User` entity
4. Create `UserRepository`
5. Create `RegisterRequest`, `LoginRequest`, `AuthResponse` DTOs
6. Create `JwtUtil` — generateToken(), extractEmail(), isTokenValid()
7. Create `AuthService` — register(), login()
8. Create `AuthController` — POST /auth/register, POST /auth/login
9. Create `SecurityConfig` — permit /auth/**, protect rest
10. Test with Postman — register + login returns JWT
11. Repeat pattern for watchlist-service (Watchlist entity, CRUD endpoints)
12. Repeat pattern for alert-service (Alert entity, ABOVE/BELOW condition types)

### Day 3 — Caching + Price Polling (price-service)
**Concepts to teach:** @Scheduled, Redis, cache-aside pattern, RestTemplate

Tasks:
1. Create price-service project
2. Add Redis dependency
3. Create PricePollerService with @Scheduled(fixedRate = 60000)
4. Mock price fetch (random ±1% movement) or use Alpha Vantage free API
5. Store price in Redis with TTL 90s: key = price:{symbol}
6. Persist to PostgreSQL price_history table
7. Expose GET /prices/{symbol} — Redis first, DB fallback

### Day 4 — Event-Driven Flow (Kafka)
**Concepts to teach:** Kafka topics, producers, consumers, consumer groups, offset commits

Tasks:
1. Run Kafka + Zookeeper via docker-compose
2. Add spring-kafka to price-service and alert-service
3. Create PriceEvent DTO (shared)
4. price-service: publish to price-updated after each poll
5. alert-service: @KafkaListener on price-updated
6. Evaluate alert conditions (ABOVE/BELOW threshold)
7. Publish AlertTriggeredEvent to alert-triggered topic
8. Test: verify messages using kafka-console-consumer

### Day 5 — News Service (MongoDB)
**Concepts to teach:** MongoDB documents, Spring Data MongoDB, TTL index, API key usage

Tasks:
1. Create news-service project
2. Add MongoDB dependency
3. Create NewsArticle @Document with TTL index (86400s)
4. Create NewsPollerService @Scheduled every 15 min
5. Call NewsAPI or Finnhub free API for each symbol
6. Upsert articles into MongoDB (avoid duplicates via URL)
7. Cache in Redis: key = news:{symbol}, TTL 10 min
8. Expose GET /news/{symbol}?limit=5

### Day 6 — Notification Service
**Concepts to teach:** Feign client, service-to-service calls, JavaMailSender (optional)

Tasks:
1. Create notification-service project
2. @KafkaListener on alert-triggered
3. Add OpenFeign dependency
4. Create NewsServiceClient @FeignClient → GET /news/{symbol}
5. Build notification message: alert info + top 3 headlines
6. Log to console (dev) — optionally send email via JavaMailSender + Mailtrap

### Day 7 — Infrastructure
**Concepts to teach:** Dockerfile, docker-compose networking, Spring Cloud Gateway, Swagger

Tasks:
1. Write Dockerfile for each service
2. Write docker-compose.yml (all services + dependencies)
3. Create api-gateway project with Spring Cloud Gateway
4. Configure routing rules in application.yml
5. Add JWT validation filter at gateway level
6. Add springdoc-openapi to each service
7. docker-compose up — test full end-to-end flow

---

## Key Interview Talking Points (to understand, not memorize)

- **Why Kafka instead of REST between services?** — Decoupling. If alert-service is down, events queue up. price-service doesn't need to know alert-service exists.
- **Why Redis for prices?** — Sub-millisecond reads. Prices are read on every alert check. PostgreSQL can't handle that frequency at scale.
- **Why MongoDB for news?** — Flexible schema. News articles have varying fields. No ALTER TABLE when structure changes.
- **Why an API Gateway?** — Single entry point. Auth handled once. Internal services trust each other without re-validating JWT.
- **Cache-aside pattern** — Check cache first. On miss, read DB, populate cache, return. Next read hits cache.
- **Consumer groups in Kafka** — Multiple instances of a service share a groupId. Kafka ensures each message is processed by only one instance → horizontal scaling.
- **At-least-once delivery** — Commit Kafka offset only after successful processing. On crash, message is re-delivered. Idempotent processing handles duplicates.

---

## Local Dev Setup

| Tool | Purpose | Status |
|---|---|---|
| Docker Desktop | Run all infrastructure | Installed |
| Java 25 | Runtime | Installed |
| Maven | Build tool | Installed |
| IntelliJ IDEA | IDE | Installed |
| Postman | API testing | Recommended |
| DBeaver | PostgreSQL inspector | Recommended |
| Offset Explorer | Kafka message inspector | Recommended (Day 4) |

OS: Windows
Shell: PowerShell (not Command Prompt — backtick line continuation)

---

## Notes for the Teaching Model

- User is Ankit Kumar, backend engineer at Oracle OFSS with ~3 years Java experience
- Comfortable with Java but new to Spring Boot, Docker, Redis, Kafka, MongoDB
- Prefers step-by-step — do not dump multiple steps at once
- Always explain WHY before showing HOW
- Wait for confirmation ("done", "looks good", paste of output) before moving to next step
- When errors occur, explain the root cause before giving the fix
- Break down every terminal command flag by flag
- The project is being built for portfolio + SDE2 interview preparation
