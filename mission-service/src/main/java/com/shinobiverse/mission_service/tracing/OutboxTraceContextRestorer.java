
package com.shinobiverse.mission_service.tracing;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.propagation.Propagator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OutboxTraceContextRestorer {

    private final Propagator propagator;

    public Span restore(String traceParent, String traceState) {

        if (traceParent == null || traceParent.isBlank()) {
            return null;
        }

        Map<String, String> headers = new HashMap<>();
        headers.put("traceparent", traceParent);

        if (traceState != null && !traceState.isBlank()) {
            headers.put("tracestate", traceState);
        }

        return propagator.extract(headers, Map::get)
                .name("outbox.publish")
                .kind(Span.Kind.SERVER)
                .start();
    }
}
