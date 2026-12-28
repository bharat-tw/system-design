# URL Shortener — Architecture

## Scope

Project 01 of the Java Backend Engineering Toolkit. The system accepts a long HTTP(S) URL, generates a short code, stores it durably, and redirects requests while recording click totals.

## Components

```text
Candidate browser
  └── React + TypeScript + Vite (static app, hosted on Vercel)
        └── HTTPS REST / JSON (CORS allowlist)
              └── Spring Boot 3 / Java 21
                    ├── Spring Security (public demo routes, explicit CORS)
                    ├── validation + controller / service / repository layers
                    ├── PostgreSQL (source of truth; Flyway-managed schema)
                    └── Redis (cache-aside redirect lookup)
```

The frontend is independently deployable and only contains the public backend base URL. It never connects directly to PostgreSQL or Redis.

## Request lifecycle

### Create
1. `POST /api/urls` accepts a validated DTO (`longUrl`, up to 2,048 characters).
2. The service parses the URI and requires an absolute HTTP or HTTPS scheme and host.
3. A cryptographically random 7-character base-62 code is generated. The repository checks for a collision and retries.
4. The record is saved to PostgreSQL; the response includes code, original URL, configured public short URL, create time and current click count.

### Redirect
1. `GET /{code}` checks Redis key `short-url:{code}`.
2. On cache miss, the target URL is read from PostgreSQL and placed in Redis. On a hit, the target comes from cache.
3. A single atomic SQL update increments the durable click counter.
4. The API responds with HTTP 302 and a `Location` header. Unknown codes return 404.

### Analytics and history
- `GET /api/urls/{code}/analytics` reads persisted click count and metadata.
- `GET /api/urls` returns up to 20 newest links.

## Data model

`short_urls(code PK, long_url, created_at, click_count)`. `click_count` is nonnegative. Flyway applies `V1__create_short_urls.sql`; Hibernate validates rather than modifies the schema.

## Scalability and trade-offs

- **Key generation:** 7 base-62 characters provide 62^7 possible codes (~3.5 trillion). Collision checks are acceptable at demo scale; high-write systems should use a bounded retry policy plus generated IDs, preallocated ranges or another collision-aware allocator. Database uniqueness remains the final guard.
- **Read path:** Redis lowers target-lookup database work for hot links. This demo currently does not set a cache TTL; add expiry, invalidation and cache-size limits before production.
- **Analytics writes:** each redirect performs a durable SQL increment for immediately consistent counts. This creates a write bottleneck at high traffic. A production alternative is durable event ingestion (e.g. Kafka) and idempotent asynchronous aggregation, accepting eventual consistency.
- **Availability:** Redis is currently required on redirect operations. A production implementation should fail over to Postgres on cache errors, use timeouts/circuit breakers and protect the DB from a cache-outage stampede.
- **Abuse:** public create/redirect endpoints need rate limiting, bot controls, destination reputation checks, reporting and operational quotas.
- **Privacy:** define retention and avoid storing user-identifying click data without a reviewed privacy policy.

## Security boundaries

Only HTTP(S) destinations are accepted; this prevents unsafe schemes such as `javascript:`. A shortener can still be abused for phishing or malware and needs layered safety controls. CORS is not authentication. All demo routes are public by design; do not treat this sample as a hardened public service.

