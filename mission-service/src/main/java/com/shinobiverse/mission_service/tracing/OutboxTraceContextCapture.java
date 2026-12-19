package com.shinobiverse.mission_service.tracing;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OutboxTraceContextCapture {

    private final Tracer tracer;
    private final Propagator propagator;

    public TraceContextData capture() {

        Span currentSpan = tracer.currentSpan();

        if (currentSpan == null) {
            return new TraceContextData(null, null);
        }

        Map<String, String> headers = new HashMap<>();

        propagator.inject(
                currentSpan.context(),
                headers,
                Map::put
        );

        return new TraceContextData(
                headers.get("traceparent"),
                headers.get("tracestate")
        );
    }

    public record TraceContextData(
            String traceParent,
            String traceState
    ) {}
}