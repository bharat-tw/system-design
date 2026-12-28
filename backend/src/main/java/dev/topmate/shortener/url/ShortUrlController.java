package dev.topmate.shortener.url;

import dev.topmate.shortener.url.UrlDtos.AnalyticsResponse;
import dev.topmate.shortener.url.UrlDtos.CreateRequest;
import dev.topmate.shortener.url.UrlDtos.CreateResponse;
import dev.topmate.shortener.url.UrlDtos.UrlResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/urls")
@Tag(name = "URL Shortener", description = "Create, inspect, and resolve short links")
public class ShortUrlController {
    private final ShortUrlService service;

    public ShortUrlController(ShortUrlService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Create a short URL", description = "Accepts an absolute HTTP or HTTPS destination and persists a new short code.")
    public ResponseEntity<CreateResponse> create(
            @Valid @RequestBody CreateRequest request,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey) {
        CreateResponse response = service.create(request.longUrl(), idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Idempotency-Replayed", Boolean.toString(response.reused()))
                .body(response);
    }

    @GetMapping
    @Operation(summary = "List recent URLs", description = "Returns up to 20 newest links from PostgreSQL.")
    public List<UrlResponse> recent() {
        return service.recent();
    }

    @GetMapping("/{code}/analytics")
    @Operation(summary = "Get click analytics", description = "Returns durable click count and metadata for a short code.")
    public AnalyticsResponse analytics(@PathVariable String code) {
        return service.analytics(code);
    }

}

