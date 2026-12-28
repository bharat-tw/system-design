CREATE UNIQUE INDEX uq_short_urls_long_url ON short_urls (long_url);

CREATE TABLE url_idempotency_keys (
    idempotency_key VARCHAR(128) PRIMARY KEY,
    long_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(12) NOT NULL REFERENCES short_urls(code) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_url_idempotency_keys_created_at ON url_idempotency_keys (created_at DESC);

