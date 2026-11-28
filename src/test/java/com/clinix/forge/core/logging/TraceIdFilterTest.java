package com.clinix.forge.core.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TraceIdFilterTest {

    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String MDC_TRACE_ID_KEY = "traceId";

    private TraceIdFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setup() {
        filter = new TraceIdFilter();

        request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/");

        response = new MockHttpServletResponse();

        MDC.clear();
    }

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    void shouldGenerateTraceIdWhenHeaderIsMissing() throws Exception {
        filter.doFilterInternal(request, response, successfulChain());

        String traceId = response.getHeader(TRACE_ID_HEADER);

        assertNotNull(traceId);
        assertDoesNotThrow(() -> UUID.fromString(traceId));
    }

    @Test
    void shouldPreserveValidIncomingTraceId() throws Exception {
        String traceId = "request-123_abc";
        request.addHeader(TRACE_ID_HEADER, traceId);

        filter.doFilterInternal(request, response, successfulChain());

        assertEquals(traceId, response.getHeader(TRACE_ID_HEADER));
    }

    @Test
    void shouldGenerateTraceIdWhenIncomingHeaderIsInvalid() throws Exception {
        request.addHeader(TRACE_ID_HEADER, "invalid trace id!");

        filter.doFilterInternal(request, response, successfulChain());

        String traceId = response.getHeader(TRACE_ID_HEADER);

        assertNotNull(traceId);
        assertDoesNotThrow(() -> UUID.fromString(traceId));
    }

    @Test
    void shouldGenerateTraceIdWhenIncomingHeaderIsTooLong() throws Exception {
        request.addHeader(TRACE_ID_HEADER, "a".repeat(129));

        filter.doFilterInternal(request, response, successfulChain());

        String traceId = response.getHeader(TRACE_ID_HEADER);

        assertNotNull(traceId);
        assertDoesNotThrow(() -> UUID.fromString(traceId));
    }

    @Test
    void shouldExecuteFilterChain() throws Exception {
        boolean[] chainExecuted = {false};

        FilterChain chain = (servletRequest, servletResponse) -> chainExecuted[0] = true;

        filter.doFilterInternal(request, response, chain);

        assertTrue(chainExecuted[0]);
    }

    @Test
    void shouldPreserveResponseStatusSetByFilterChain() throws Exception {
        FilterChain chain =
                (servletRequest, servletResponse) ->
                        ((MockHttpServletResponse) servletResponse).setStatus(404);

        filter.doFilterInternal(request, response, chain);

        assertEquals(404, response.getStatus());
    }

    @Test
    void shouldRestorePreviousMdcTraceIdAfterRequest() throws Exception {
        MDC.put(MDC_TRACE_ID_KEY, "previous-trace-id");
        request.addHeader(TRACE_ID_HEADER, "current-trace-id");

        filter.doFilterInternal(request, response, successfulChain());

        assertEquals("previous-trace-id", MDC.get(MDC_TRACE_ID_KEY));
    }

    @Test
    void shouldRemoveMdcTraceIdWhenNoPreviousValueExists() throws Exception {
        request.addHeader(TRACE_ID_HEADER, "current-trace-id");

        filter.doFilterInternal(request, response, successfulChain());

        assertNull(MDC.get(MDC_TRACE_ID_KEY));
    }

    @Test
    void shouldRestoreMdcTraceIdWhenFilterChainThrows() {
        MDC.put(MDC_TRACE_ID_KEY, "previous-trace-id");

        FilterChain failingChain =
                (servletRequest, servletResponse) -> {
                    throw new ServletException("Simulated failure");
                };

        ServletException exception =
                assertThrows(
                        ServletException.class, () -> filter.doFilterInternal(request, response, failingChain));

        assertEquals("Simulated failure", exception.getMessage());
        assertEquals("previous-trace-id", MDC.get(MDC_TRACE_ID_KEY));
    }

    private FilterChain successfulChain() {
        return (servletRequest, servletResponse) -> {
        };
    }
}
