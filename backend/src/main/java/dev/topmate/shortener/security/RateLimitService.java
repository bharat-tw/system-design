package dev.topmate.shortener.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {
    private static final DefaultRedisScript<Long> FIXED_WINDOW_COUNTER = new DefaultRedisScript<>(
            "local count = redis.call('INCR', KEYS[1]); " +
                    "if count == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end; " +
                    "return count",
            Long.class);

    private final StringRedisTemplate redis;
    private final int maxRequests;
    private final int windowSeconds;

    public RateLimitService(
            StringRedisTemplate redis,
            @Value("${app.rate-limit.create.max-requests:20}") int maxRequests,
            @Value("${app.rate-limit.create.window-seconds:60}") int windowSeconds) {
        if (maxRequests < 1 || windowSeconds < 1) {
            throw new IllegalArgumentException("Rate-limit settings must be positive");
        }
        this.redis = redis;
        this.maxRequests = maxRequests;
        this.windowSeconds = windowSeconds;
    }

    public Decision consume(String clientAddress) {
        String key = "rate-limit:create:" + hash(clientAddress);
        Long count = redis.execute(FIXED_WINDOW_COUNTER, List.of(key), Integer.toString(windowSeconds));
        if (count == null) {
            throw new IllegalStateException("Redis did not return a rate-limit counter");
        }
        return new Decision(count, maxRequests, windowSeconds);
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public record Decision(long requestCount, int limit, int windowSeconds) {
        public long remaining() {
            return Math.max(0, limit - requestCount);
        }

        public boolean allowed() {
            return requestCount <= limit;
        }
    }
}

