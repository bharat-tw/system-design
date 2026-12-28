package dev.topmate.shortener.url;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {
    @Mock ShortUrlRepository repository;
    @Mock UrlIdempotencyKeyRepository idempotencyKeyRepository;
    @Mock StringRedisTemplate redis;
    @Mock ValueOperations<String, String> valueOperations;


    private ShortUrlService service() {
        return new ShortUrlService(repository, idempotencyKeyRepository, redis, "https://sho.rt");
    }

    @Test
    void createsShortUrlForHttpDestination() {
        when(repository.findFirstByLongUrlOrderByCreatedAtAscCodeAsc("https://example.com/a?b=c"))
                .thenReturn(Optional.empty());
        when(repository.insertIfAbsent(anyString(), anyString(), any())).thenReturn(1);
        when(repository.findByCode(anyString())).thenAnswer(invocation ->
                Optional.of(new ShortUrl(invocation.getArgument(0), "https://example.com/a?b=c")));

        var result = service().create("https://example.com/a?b=c", null);

        assertTrue(result.code().matches("[0-9a-zA-Z]{7}"));
        assertEquals("https://sho.rt/" + result.code(), result.shortUrl());
        assertEquals("https://example.com/a?b=c", result.longUrl());
        assertFalse(result.reused());
    }

    @Test
    void deduplicatesTheSameNormalizedDestination() {
        ShortUrl existing = new ShortUrl("abc1234", "https://example.com/same");
        when(repository.findFirstByLongUrlOrderByCreatedAtAscCodeAsc(existing.getLongUrl()))
                .thenReturn(Optional.of(existing));

        var first = service().create(existing.getLongUrl(), null);
        var second = service().create(existing.getLongUrl(), null);

        assertEquals(first.code(), second.code());
        assertTrue(second.reused());
        verify(repository, never()).insertIfAbsent(anyString(), anyString(), any());
    }

    @Test
    void replaysAnIdempotentRequestWithTheOriginalCode() {
        ShortUrl existing = new ShortUrl("abc1234", "https://example.com/same");
        when(idempotencyKeyRepository.findByIdempotencyKey("request-123"))
                .thenReturn(Optional.of(new UrlIdempotencyKey("request-123", existing.getLongUrl(), existing.getCode())));
        when(repository.findByCode(existing.getCode())).thenReturn(Optional.of(existing));

        var replay = service().create(existing.getLongUrl(), "request-123");

        assertEquals(existing.getCode(), replay.code());
        assertTrue(replay.reused());
        verify(idempotencyKeyRepository, never()).insertIfAbsent(anyString(), anyString(), anyString());
    }

    @Test
    void rejectsReusingAnIdempotencyKeyWithDifferentUrl() {
        when(idempotencyKeyRepository.findByIdempotencyKey("request-123"))
                .thenReturn(Optional.of(new UrlIdempotencyKey("request-123", "https://example.com/first", "abc1234")));

        assertThrows(IdempotencyKeyConflictException.class,
                () -> service().create("https://example.com/second", "request-123"));
    }

    @Test
    void rejectsNonHttpSchemesBeforePersistence() {
        assertThrows(IllegalArgumentException.class, () -> service().create("javascript:alert(1)", null));
        verify(repository, never()).insertIfAbsent(anyString(), anyString(), any());
    }

    @Test
    void resolvesFromCacheAndPersistsClickAtomically() {
        when(redis.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("short-url:abc1234")).thenReturn("https://example.com");
        when(repository.incrementClickCount("abc1234")).thenReturn(1);

        assertEquals("https://example.com", service().resolveAndRecordClick("abc1234"));
        verify(repository, never()).findByCode("abc1234");
        verify(repository).incrementClickCount("abc1234");
    }

    @Test
    void warmsCacheOnMissAndRecordsClick() {
        when(redis.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("short-url:abc1234")).thenReturn(null);
        when(repository.findByCode("abc1234")).thenReturn(Optional.of(new ShortUrl("abc1234", "https://example.com")));
        when(repository.incrementClickCount("abc1234")).thenReturn(1);

        assertEquals("https://example.com", service().resolveAndRecordClick("abc1234"));
        verify(valueOperations).set("short-url:abc1234", "https://example.com", Duration.ofHours(24));
    }
}


