package com.shinobiverse.mission_service.service.impl;

import com.shinobiverse.mission_service.dto.event.ClaimedOutboxEvent;
import com.shinobiverse.mission_service.service.OutboxClaimService;
import com.shinobiverse.mission_service.service.OutboxStateService;
import com.shinobiverse.mission_service.tracing.OutboxTraceContextRestorer;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublishingService {

    private static final int BATCH_SIZE = 50;
    private static final int MAX_ATTEMPTS = 5;

    private final OutboxClaimService outboxClaimService;
    private final OutboxStateService outboxStateService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxTraceContextRestorer traceContextRestorer;
    private final Tracer tracer;

    private final String workerId = UUID.randomUUID().toString();

    public void publishPendingEvents() {

        List<ClaimedOutboxEvent> events =
                outboxClaimService.claimBatch(
                        workerId,
                        BATCH_SIZE,
                        Duration.ofSeconds(60)
                );

        for (ClaimedOutboxEvent event : events) {
            publish(event);
        }
    }

    private void publish(ClaimedOutboxEvent event) {

        Span span = null;

        try {
            span = traceContextRestorer.restore(
                    event.traceParent(),
                    event.traceState()
            );

            // Make the restored trace span current while publishing.
            try (Tracer.SpanInScope ignored =
                         span != null ? tracer.withSpan(span) : null) {

                ProducerRecord<String, String> record =
                        new ProducerRecord<>(
                                event.topic(),
                                event.id().toString(),
                                event.payload()
                        );

                // Preserve the custom correlation ID.
                if (event.correlationId() != null
                        && !event.correlationId().isBlank()) {

                    record.headers().add(
                            new RecordHeader(
                                    "X-Correlation-ID",
                                    event.correlationId()
                                            .getBytes(StandardCharsets.UTF_8)
                            )
                    );
                }

                // Wait for Kafka acknowledgement.
                kafkaTemplate.send(record).get(10, TimeUnit.SECONDS);
            }

            // Update the Outbox only after Kafka acknowledges the message.
            outboxStateService.markPublished(
                    event.id(),
                    workerId
            );

            log.info(
                    "Outbox event published successfully: {}",
                    event.id()
            );

        } catch (InterruptedException exception) {

            handleFailure(event, exception);

            // Restore the interrupted status after handling the failure.
            Thread.currentThread().interrupt();

        } catch (Exception exception) {

            handleFailure(event, exception);

        } finally {

            // End only the publisher span created by the restorer.
            if (span != null) {
                span.end();
            }
        }
    }

    private void handleFailure(
            ClaimedOutboxEvent event,
            Exception exception
    ) {

        log.error(
                "Failed to publish outbox event: {}",
                event.id(),
                exception
        );

        try {
            outboxStateService.markFailed(
                    event.id(),
                    workerId,
                    exception.getMessage(),
                    MAX_ATTEMPTS
            );

        } catch (Exception stateException) {

            log.error(
                    "Could not update outbox state for event: {}",
                    event.id(),
                    stateException
            );
        }
    }
}
