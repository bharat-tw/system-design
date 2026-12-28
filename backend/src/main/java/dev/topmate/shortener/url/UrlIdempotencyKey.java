package dev.topmate.shortener.url;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "url_idempotency_keys")
public class UrlIdempotencyKey {
    @Id
    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "long_url", nullable = false, length = 2048)
    private String longUrl;

    @Column(name = "short_code", nullable = false, length = 12)
    private String shortCode;

    protected UrlIdempotencyKey() { }

    public UrlIdempotencyKey(String idempotencyKey, String longUrl, String shortCode) {
        this.idempotencyKey = idempotencyKey;
        this.longUrl = longUrl;
        this.shortCode = shortCode;
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public String getLongUrl() { return longUrl; }
    public String getShortCode() { return shortCode; }
}

