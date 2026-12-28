package dev.topmate.shortener.url;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, String> {
    Optional<ShortUrl> findByCode(String code);
    Optional<ShortUrl> findFirstByLongUrlOrderByCreatedAtAscCodeAsc(String longUrl);
    List<ShortUrl> findTop20ByOrderByCreatedAtDesc();

    @Modifying
    @Query(value = "INSERT INTO short_urls (code, long_url, created_at, click_count) " +
            "VALUES (:code, :longUrl, :createdAt, 0) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("code") String code, @Param("longUrl") String longUrl,
                       @Param("createdAt") java.time.Instant createdAt);

    @Modifying
    @Query("update ShortUrl url set url.clickCount = url.clickCount + 1 where url.code = :code")
    int incrementClickCount(@Param("code") String code);
}


