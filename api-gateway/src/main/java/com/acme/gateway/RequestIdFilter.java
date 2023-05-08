package com.acme.gateway;

import io.micrometer.tracing.Baggage;
import io.micrometer.tracing.BaggageInScope;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Makes sure every request entering the platform carries a request id.
 *
 * <p>The id travels as tracing baggage, so downstream services receive it on every
 * outgoing call and log it in the {@code request_id} field.
 */
@Component
public class RequestIdFilter extends OncePerRequestFilter {

    static final String BAGGAGE_KEY = "x-request-id";
    static final String HEADER = "X-Request-Id";

    private final Tracer tracer;

    public RequestIdFilter(ObjectProvider<Tracer> tracer) {
        this.tracer = tracer.getIfAvailable(() -> Tracer.NOOP);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Baggage existing = tracer.getBaggage(BAGGAGE_KEY);
        String current = existing != null ? existing.get() : null;
        if (current != null && !current.isBlank()) {
            response.setHeader(HEADER, current);
            chain.doFilter(request, response);
            return;
        }
        String requestId = UUID.randomUUID().toString();
        try (BaggageInScope ignored = tracer.createBaggageInScope(BAGGAGE_KEY, requestId)) {
            response.setHeader(HEADER, requestId);
            chain.doFilter(request, response);
        }
    }
}
