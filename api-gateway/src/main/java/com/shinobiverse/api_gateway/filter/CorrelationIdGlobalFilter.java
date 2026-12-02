package com.shinobiverse.api_gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@Slf4j
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID = "X-Correlation-ID";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        long startTime = System.currentTimeMillis();

        String correlationId = exchange.getRequest()
                .getHeaders()
                .getFirst(CORRELATION_ID);

        // Validate an incoming correlation ID.
        if (correlationId == null ||
                !correlationId.matches("[a-zA-Z0-9._-]{1,100}")) {
            correlationId = UUID.randomUUID().toString();
        }

        String finalCorrelationId = correlationId;
        ServerHttpRequest mutatedRequest = exchange.getRequest()
                .mutate()
                .headers(headers -> headers.set(CORRELATION_ID, finalCorrelationId))
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        // Add correlation ID to the response.
        mutatedExchange.getResponse()
                .getHeaders()
                .set(CORRELATION_ID, correlationId);

        log.info(
                "Incoming Request | Correlation ID: {} | Method: {} | Path: {}",
                correlationId,
                mutatedRequest.getMethod(),
                mutatedRequest.getURI().getPath()
        );

        return chain.filter(mutatedExchange)
                .doFinally(signalType -> {
                    long duration = System.currentTimeMillis() - startTime;

                    log.info(
                            "Outgoing Response | Correlation ID: {} | Status: {} | Duration: {} ms",
                            finalCorrelationId,
                            mutatedExchange.getResponse().getStatusCode(),
                            duration
                    );
                });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}