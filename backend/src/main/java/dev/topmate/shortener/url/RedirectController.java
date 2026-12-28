package dev.topmate.shortener.url;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Redirect", description = "Resolve short codes to destination URLs")
public class RedirectController {
    private final ShortUrlService service;

    public RedirectController(ShortUrlService service) {
        this.service = service;
    }

    @GetMapping("/{code:[0-9a-zA-Z]{7}}")
    @Operation(summary = "Resolve a short URL", description = "Records a click and responds with HTTP 302 to the destination.")
    public ResponseEntity<Void> getUrl(@PathVariable String code) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(service.resolveAndRecordClick(code)))
                .build();
    }
}

