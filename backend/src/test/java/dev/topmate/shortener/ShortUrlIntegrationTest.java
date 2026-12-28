package dev.topmate.shortener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import dev.topmate.shortener.security.RateLimitService;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import dev.topmate.shortener.url.ShortUrlRepository;
import dev.topmate.shortener.url.ShortUrlService;
import java.time.Instant;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ShortUrlIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("app.public-base-url", () -> "https://sho.rt");
    }

    @Autowired MockMvc mockMvc;
    @Autowired ShortUrlRepository repository;
    @Autowired ShortUrlService service;
    @MockitoBean StringRedisTemplate redis;
    @MockitoBean RateLimitService rateLimitService;
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, String> valueOperations = org.mockito.Mockito.mock(ValueOperations.class);

    @BeforeEach
    void configureRedis() {
        when(redis.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(org.mockito.ArgumentMatchers.anyString())).thenReturn(null);
        when(rateLimitService.consume(anyString())).thenReturn(new RateLimitService.Decision(1, 20, 60));
    }

    @Test
    void createsListsRedirectsAndTracksAnalytics() throws Exception {
        String response = mockMvc.perform(post("/api/urls")
                        .contentType("application/json")
                        .header("Idempotency-Key", "journey-request-001")
                        .content("{\"longUrl\":\"https://example.com/real-demo\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").isNotEmpty())
                .andExpect(jsonPath("$.shortUrl").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String code = com.jayway.jsonpath.JsonPath.read(response, "$.code");

        mockMvc.perform(post("/api/urls")
                        .contentType("application/json")
                        .header("Idempotency-Key", "journey-request-001")
                        .content("{\"longUrl\":\"https://example.com/real-demo\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Idempotency-Replayed", "true"))
                .andExpect(jsonPath("$.code").value(code));

        mockMvc.perform(post("/api/urls")
                        .contentType("application/json")
                        .header("Idempotency-Key", "journey-request-001")
                        .content("{\"longUrl\":\"https://example.com/different-target\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/urls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value(code));

        mockMvc.perform(get("/" + code))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/real-demo"));

        mockMvc.perform(get("/api/urls/" + code + "/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clicks").value(1));
    }

    @Test
    void rejectsUnsupportedProtocols() throws Exception {
        mockMvc.perform(post("/api/urls").contentType("application/json")
                        .content("{\"longUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void preservesLegacyCodesAndReusesTheOldestDuplicateUrl() {
        String longUrl = "https://example.com/legacy-duplicate";
        repository.insertIfAbsent("old0001", longUrl, Instant.parse("2024-01-01T00:00:00Z"));
        repository.insertIfAbsent("new0001", longUrl, Instant.parse("2025-01-01T00:00:00Z"));

        var result = service.create(longUrl, null);

        assertEquals("old0001", result.code());
        assertTrue(result.reused());
        assertTrue(repository.findByCode("new0001").isPresent());
    }
}

