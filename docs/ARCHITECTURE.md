# Architecture

## System Overview

Expense Tracker is a Spring Boot REST API providing JWT-authenticated expense management with Redis-backed caching for the expense summary endpoint.

```mermaid
flowchart TD
    Client["Client (Postman / Frontend)"]

    subgraph "Spring Boot Application"
        Controller["ExpenseController"]
        Service["ExpenseService"]
        CacheService["ExpenseSummaryCacheService"]
        JwtFilter["JwtAuthenticationFilter"]
    end

    Redis[("Redis 7\n(Cache)")]
    Postgres[("PostgreSQL 16\n(Source of Truth)")]

    Client -->|"JWT Bearer token"| JwtFilter
    JwtFilter --> Controller
    Controller --> Service
    Service -->|"GET /summary"| CacheService
    CacheService -->|"HIT"| Service
    CacheService -->|"MISS"| Postgres
    Postgres -->|"summary row"| CacheService
    CacheService -->|"SET + TTL"| Redis
    CacheService -->|"result"| Service
    Service --> Controller
    Controller --> Client

    Service -->|"POST/PUT/DELETE\ninvalidate"| CacheService
    CacheService -->|"DEL key"| Redis
```

---

## Authentication Flow

```
POST /auth/register   →  AuthService  →  UserRepository (save)
POST /auth/login      →  AuthService  →  AuthenticationManager  →  JwtService (generate token)
GET  /expenses/**     →  JwtAuthenticationFilter  →  SecurityContext  →  Controller
```

All `/expenses/**` endpoints require a valid `Authorization: Bearer <token>` header.  
`/auth/**`, `/swagger-ui/**`, and `/v3/api-docs/**` are public.

---

## Expense Ownership

Every `Expense` entity is associated with a `User` via a `@ManyToOne` relationship.  
All repository queries are scoped by `User` (e.g. `findByIdAndUser(id, user)`) so users can never read, update, or delete another user's expenses.

---

## PostgreSQL — Source of Truth

PostgreSQL 16 is the persistent store for all user and expense data.

- `users` table: id, username, email, password (BCrypt-hashed)
- `expenses` table: id, title, amount, category, date, description, receipt_path, user_id

Hibernate's `ddl-auto=update` manages schema evolution.  
PostgreSQL aggregation queries (JPQL `SUM` + `COUNT`) calculate expense summaries efficiently at the database level rather than loading all rows into Java.

---

## Redis — Cache Layer

Redis 7 caches expense summaries to avoid repeated aggregation queries on read-heavy workloads.

**Redis is never the source of truth.** If Redis is unavailable, all reads fall back to PostgreSQL transparently.

### Cache-aside Strategy

```
GET /expenses/summary
        │
        ▼
  Redis lookup
     /       \
   HIT       MISS
    │           │
    │         PostgreSQL aggregation
    │           │
    │         Redis SET (with TTL)
    │           │
    └─────┬─────┘
          │
       Response
```

### Cache Key Design

```
expense:summary:user:{userId}
```

Example: `expense:summary:user:1`

Keys are scoped to a single user. Eviction never touches other users' keys.

### TTL Strategy

Default TTL: **5 minutes** (configurable via `expense.summary.cache.ttl`).

TTL is a freshness *safeguard*, not the primary invalidation mechanism.  
Explicit invalidation (on write) ensures the cache stays current. TTL handles edge cases where invalidation might be missed (e.g. direct database modifications).

**Do not rely on TTL alone to guarantee freshness.**

### Cache Invalidation

The cache entry for a user is evicted after any successful write that changes that user's expense data:

| Operation | Triggers eviction of |
|---|---|
| `POST /expenses` | `expense:summary:user:{userId}` |
| `PUT /expenses/{id}` | `expense:summary:user:{userId}` |
| `DELETE /expenses/{id}` | `expense:summary:user:{userId}` |

Eviction is **user-scoped** — creating an expense for user A never affects user B's cache.

---

## Redis Failure Behavior

`ExpenseSummaryCacheService` wraps all Redis operations in try/catch blocks.

| Redis operation | On exception |
|---|---|
| `get(userId)` | Returns `null` (treated as cache miss) — falls back to PostgreSQL |
| `put(userId, summary)` | Logs WARN, increments `expense.cache.errors`, skips cache write |
| `evict(userId)` | Logs WARN, increments `expense.cache.errors`, skips eviction |

**Redis unavailability never causes a 5xx error on `GET /expenses/summary`.** The endpoint always returns a correct PostgreSQL result even when Redis is down.

---

## Micrometer Metrics / Observability

Spring Boot Actuator exposes Micrometer metrics at `/actuator/metrics` to authenticated ADMIN accounts. Supply an administrator bearer token for the metric requests below.

| Metric | Description |
|---|---|
| `expense.cache.hits` | Number of Redis cache hits |
| `expense.cache.misses` | Number of Redis cache misses |
| `expense.cache.errors` | Number of Redis operation errors |

### Cache Hit Ratio

```
cache hit ratio = hits / (hits + misses) × 100
```

**Example** (illustrative, not actual measurements):  
After 100 requests: 85 hits, 15 misses → 85% hit ratio.

Retrieve live metrics:

```
GET /actuator/metrics/expense.cache.hits
GET /actuator/metrics/expense.cache.misses
GET /actuator/metrics/expense.cache.errors
```

---

## Testing Strategy

### Unit Tests (no external services required)

| Test class | What is tested |
|---|---|
| `ExpenseServiceTest` | CRUD operations, cache eviction on write, cache-aside HIT/MISS/fallback |
| `ExpenseSummaryCacheServiceTest` | Redis get/put/evict, Micrometer counters, Redis exception handling, buildKey format |

All unit tests use Mockito. No real Redis or PostgreSQL required.

### Context Integration Test

`ExpenseTrackerApplicationTests` loads the full Spring context with:
- H2 in-memory database (PostgreSQL compatibility mode)
- Mocked `RedisConnectionFactory` and `RedisTemplate`

No external services required for CI.

---

## Performance Measurement Methodology

### Before Redis

```
GET /expenses/summary
 → PostgreSQL: SELECT SUM(amount), COUNT(id) FROM expenses WHERE user_id = ?
```

Every request executes a database aggregation query.

### After Redis

**First request (cache MISS):**
```
GET /expenses/summary
 → Redis: GET expense:summary:user:1  → (nil)
 → PostgreSQL: SELECT SUM(amount), COUNT(id) FROM expenses WHERE user_id = ?
 → Redis: SET expense:summary:user:1 <json> EX 300
```

**Subsequent requests (cache HIT):**
```
GET /expenses/summary
 → Redis: GET expense:summary:user:1  → {"totalAmount":..., "expenseCount":...}
```

### Measuring Response Time (Postman)

1. Send `GET /expenses/summary` with a valid Bearer token.
2. Record response time from Postman's response tab.
3. Send the same request again immediately.
4. Compare: the second request (cache HIT) should return faster.

### Measuring PostgreSQL Query Count

Enable `spring.jpa.show-sql=true` (already enabled in development config).  
A cache HIT produces **zero** SQL queries in the logs.  
A cache MISS produces one `SELECT` query.

### Measuring Cache Metrics

```
GET /actuator/metrics/expense.cache.hits
GET /actuator/metrics/expense.cache.misses
```

---

## Cache Stampede (Thundering Herd)

**Known limitation:** If many requests arrive simultaneously while the cache is empty (e.g. after a restart or after cache expiry), multiple requests may all experience a cache miss and send concurrent aggregation queries to PostgreSQL.

```
t=0: Request A → MISS → PostgreSQL query
t=0: Request B → MISS → PostgreSQL query   (stampede)
t=0: Request C → MISS → PostgreSQL query
t=1: All three write the same value to Redis
```

**Current decision:** The expense summary query is inexpensive (indexed aggregation on a single user's rows). PostgreSQL can handle a handful of concurrent identical queries without risk. This implementation prioritizes simplicity over distributed locking.

**Future mitigation options (not yet implemented):**
- Request coalescing / single-flight pattern
- Distributed locking with `SETNX` or Redisson
- Probabilistic early expiration

---

## Trade-offs

| Decision | Trade-off |
|---|---|
| Cache-aside over `@Cacheable` | More explicit control; visible failure behavior |
| Manual `evict()` in service methods | Requires discipline to call evict on every write path |
| 5-minute TTL | Stale data up to 5 minutes if eviction is missed; low complexity |
| TTL + explicit invalidation | Belt-and-suspenders freshness; safe for production |
| H2 for context tests | Fast CI; no PostgreSQL container needed for unit/context tests |
| `@MockBean` for Redis in context test | Prevents CI failure when no Redis container is present |
