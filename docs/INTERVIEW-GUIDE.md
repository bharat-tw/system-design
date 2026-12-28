# Interview practice — URL Shortener

## System design prompts and answer notes

### How do you choose a short-code length?
A base-62 alphabet with seven characters has 62^7 (~3.5 trillion) combinations. Estimate writes and retained links to size the namespace, and include operational safety margin. Random generation needs a unique constraint, collision metrics and a bounded retry policy. Sequential or preallocated IDs improve uniqueness but reveal volume/order unless encoded or obfuscated.

### How would you handle hot links?
Cache code-to-target mappings with TTL and a cache-aside strategy. Use single-flight/request coalescing for cold hot keys, protect the database with circuit breakers and rate limits, and consider CDN caching only when redirect and analytics semantics permit it.

### Where should click analytics be counted?
This sample atomically increments PostgreSQL for immediate, durable consistency. At scale, publish click events to a durable broker, aggregate asynchronously and make consumers idempotent. Decide whether at-least-once delivery with deduplication or approximate counters are acceptable.

### How do you handle deletion or destination updates?
Invalidate cache entries on mutation, use bounded TTL as a safety net, and include a version in cache keys if concurrent updates are possible. Define expected redirect behavior for expired/deleted links.

### How do you mitigate malicious links and abuse?
Normalize URLs, restrict schemes, use reputation scanning and reporting, enforce quotas/rate limits, protect admin actions, review privacy/retention, and offer an interstitial warning for untrusted domains. CORS is not an abuse control.

### What happens if Redis fails?
A production service should fall back to PostgreSQL with bounded timeouts, circuit breaking and load shedding, and be able to rebuild cache entries. This learning implementation currently needs reachable Redis for redirects; explicitly treat this as a hardening exercise.

## Further exercises

1. Add custom aliases and expiry with Flyway migration and conflict responses.
2. Add Redis TTL and a resilient cache fallback.
3. Add per-IP rate limiting and abuse telemetry.
4. Move click ingestion to Kafka and compare synchronous vs eventual analytics.
5. Add Testcontainers for Redis and exercise eviction/failure behavior.
6. Add OpenTelemetry traces, structured logs and service-level metrics.

