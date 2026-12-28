package dev.topmate.shortener.url;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class UrlDtos {
    private UrlDtos() { }

    public record CreateRequest(@NotBlank @Size(max = 2048) String longUrl) { }
    public record UrlResponse(String code, String longUrl, String shortUrl, Instant createdAt, long clicks) { }
    public record CreateResponse(String code, String longUrl, String shortUrl, Instant createdAt,
                                 long clicks, boolean reused) { }
    public record AnalyticsResponse(String code, String longUrl, long clicks, Instant createdAt) { }
}

