package dev.topmate.shortener.url;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UrlIdempotencyKeyRepository extends JpaRepository<UrlIdempotencyKey, String> {
    Optional<UrlIdempotencyKey> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query(value = "INSERT INTO url_idempotency_keys (idempotency_key, long_url, short_code) " +
            "VALUES (:key, :longUrl, :code) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("key") String key, @Param("longUrl") String longUrl,
                       @Param("code") String code);
}

