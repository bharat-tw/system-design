package dev.topmate.shortener.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@ExtendWith(MockitoExtension.class)
class CreateRateLimitFilterTest {
    @Mock RateLimitService rateLimitService;

    @Test
    void returns429WhenTheClientExceedsItsCreateQuota() throws Exception {
        when(rateLimitService.consume("203.0.113.7"))
                .thenReturn(new RateLimitService.Decision(21, 20, 60));
        CreateRateLimitFilter filter = new CreateRateLimitFilter(rateLimitService);
        MockHttpServletRequest request = request("203.0.113.7");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean downstreamCalled = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> downstreamCalled.set(true));

        assertEquals(429, response.getStatus());
        assertEquals("60", response.getHeader("Retry-After"));
        assertEquals("0", response.getHeader("X-RateLimit-Remaining"));
        assertTrue(response.getContentAsString().contains("rate limit exceeded"));
        assertFalse(downstreamCalled.get());
        verify(rateLimitService).consume("203.0.113.7");
    }

    @Test
    void allowsRequestsWithinTheQuota() throws Exception {
        when(rateLimitService.consume("203.0.113.7"))
                .thenReturn(new RateLimitService.Decision(3, 20, 60));
        CreateRateLimitFilter filter = new CreateRateLimitFilter(rateLimitService);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean downstreamCalled = new AtomicBoolean(false);

        filter.doFilter(request("203.0.113.7"), response, (req, res) -> downstreamCalled.set(true));

        assertTrue(downstreamCalled.get());
        assertEquals("17", response.getHeader("X-RateLimit-Remaining"));
    }

    private MockHttpServletRequest request(String clientAddress) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("POST");
        request.setServletPath("/api/urls");
        request.setRemoteAddr(clientAddress);
        return request;
    }
}

