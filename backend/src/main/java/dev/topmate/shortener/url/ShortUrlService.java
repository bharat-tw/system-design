package dev.topmate.shortener.url;

import dev.topmate.shortener.url.UrlDtos.AnalyticsResponse;
import dev.topmate.shortener.url.UrlDtos.CreateResponse;
import dev.topmate.shortener.url.UrlDtos.UrlResponse;
import java.net.URI;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShortUrlService {
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_LENGTH = 7;
    private static final int MAX_CODE_INSERT_ATTEMPTS = 5;
    private static final Duration REDIRECT_CACHE_TTL = Duration.ofHours(24);

    private final ShortUrlRepository repository;
    private final UrlIdempotencyKeyRepository idempotencyKeyRepository;
    private final StringRedisTemplate redis;
    private final String publicBaseUrl;

    public ShortUrlService(ShortUrlRepository repository, UrlIdempotencyKeyRepository idempotencyKeyRepository,
                           StringRedisTemplate redis,
                           @Value("${app.public-base-url:http://localhost:8080}") String publicBaseUrl) {
        this.repository = repository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.redis = redis;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/$", "");
    }

    @Transactional
    public CreateResponse create(String longUrl, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.matches("[A-Za-z0-9._:-]{1,128}")) {
            throw new IllegalArgumentException("Idempotency-Key must be 1-128 safe characters");
        }
        URI uri;
        try {
            uri = URI.create(longUrl.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Enter a valid absolute HTTP or HTTPS URL");
        }
        if (uri.getHost() == null || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("Only absolute HTTP and HTTPS URLs are accepted");
        }

        String normalizedUrl = uri.toASCIIString();
        if (idempotencyKey != null) {
            var priorRequest = idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey);
            if (priorRequest.isPresent()) {
                if (!priorRequest.get().getLongUrl().equals(normalizedUrl)) {
                    throw new IdempotencyKeyConflictException(idempotencyKey);
                }
                ShortUrl priorUrl = repository.findByCode(priorRequest.get().getShortCode())
                        .orElseThrow(() -> new UrlNotFoundException(priorRequest.get().getShortCode()));
                return toCreateResponse(priorUrl, true);
            }
        }

        UrlResolution resolution = findOrCreateUrl(normalizedUrl);
        ShortUrl saved = resolution.url();
        if (idempotencyKey == null) {
            return toCreateResponse(saved, resolution.reused());
        }

        int inserted = idempotencyKeyRepository.insertIfAbsent(idempotencyKey, normalizedUrl, saved.getCode());
        if (inserted == 0) {
            var concurrentRequest = idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new IllegalStateException("Idempotency key conflict was not visible"));
            if (!concurrentRequest.getLongUrl().equals(normalizedUrl)) {
                throw new IdempotencyKeyConflictException(idempotencyKey);
            }
            saved = repository.findByCode(concurrentRequest.getShortCode())
                    .orElseThrow(() -> new UrlNotFoundException(concurrentRequest.getShortCode()));
            return toCreateResponse(saved, true);
        }
        return toCreateResponse(saved, resolution.reused());
    }

    @Transactional(readOnly = true)
    public List<UrlResponse> recent() {
        return repository.findTop20ByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse analytics(String code) {
        ShortUrl url = repository.findByCode(code).orElseThrow(() -> new UrlNotFoundException(code));
        return new AnalyticsResponse(url.getCode(), url.getLongUrl(), url.getClickCount(), url.getCreatedAt());
    }

    @Transactional
    public String resolveAndRecordClick(String code) {
        String key = "short-url:" + code;
        String cachedUrl = redis.opsForValue().get(key);
        String targetUrl = cachedUrl;
        if (targetUrl == null) {
            ShortUrl url = repository.findByCode(code).orElseThrow(() -> new UrlNotFoundException(code));
            targetUrl = url.getLongUrl();
            redis.opsForValue().set(key, targetUrl, REDIRECT_CACHE_TTL);
        }
        if (repository.incrementClickCount(code) == 0) {
            redis.delete(key);
            throw new UrlNotFoundException(code);
        }
        return targetUrl;
    }

    private String generateCode() {
        return RANDOM.ints(CODE_LENGTH, 0, ALPHABET.length())
                .mapToObj(ALPHABET::charAt)
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    private UrlResolution findOrCreateUrl(String normalizedUrl) {
        var existing = repository.findFirstByLongUrlOrderByCreatedAtAscCodeAsc(normalizedUrl);
        if (existing.isPresent()) {
            return new UrlResolution(existing.get(), true);
        }

        for (int attempt = 0; attempt < MAX_CODE_INSERT_ATTEMPTS; attempt++) {
            String code = generateCode();
            if (repository.insertIfAbsent(code, normalizedUrl, Instant.now()) == 1) {
                ShortUrl inserted = repository.findByCode(code)
                        .orElseThrow(() -> new IllegalStateException("Inserted URL was not readable"));
                return new UrlResolution(inserted, false);
            }
            existing = repository.findFirstByLongUrlOrderByCreatedAtAscCodeAsc(normalizedUrl);
            if (existing.isPresent()) {
                return new UrlResolution(existing.get(), true);
            }
        }
        throw new IllegalStateException("Could not allocate a unique short code after several attempts");
    }

    private record UrlResolution(ShortUrl url, boolean reused) { }

    private UrlResponse toResponse(ShortUrl url) {
        return new UrlResponse(url.getCode(), url.getLongUrl(), publicBaseUrl + "/" + url.getCode(),
                url.getCreatedAt(), url.getClickCount());
    }

    private CreateResponse toCreateResponse(ShortUrl url, boolean reused) {
        return new CreateResponse(url.getCode(), url.getLongUrl(), publicBaseUrl + "/" + url.getCode(),
                url.getCreatedAt(), url.getClickCount(), reused);
    }
}


