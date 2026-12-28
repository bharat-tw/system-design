CREATE TABLE short_urls (
    code VARCHAR(12) PRIMARY KEY,
    long_url VARCHAR(2048) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    click_count BIGINT NOT NULL DEFAULT 0 CHECK (click_count >= 0)
);

CREATE INDEX idx_short_urls_created_at ON short_urls (created_at DESC);

