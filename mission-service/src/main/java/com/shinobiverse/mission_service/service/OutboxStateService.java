package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.entity.OutboxEvent;
import com.shinobiverse.mission_service.enums.OutboxStatus;
import com.shinobiverse.mission_service.repository.OutboxEventRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxStateService {

    private final OutboxEventRepository outboxEventRepository;
    private final MeterRegistry meterRegistry;

    @Transactional
    public void markPublished(UUID eventId, String workerId) {

        OutboxEvent event = getOwnedEvent(eventId, workerId);

        event.setStatus(OutboxStatus.PUBLISHED);
        event.setPublishedAt(Instant.now());
        event.setClaimedBy(null);
        event.setLockedUntil(null);
        event.setNextAttemptAt(null);
        event.setLastError(null);
        meterRegistry.counter(
                "shinobiverse.outbox.published"
        ).increment();
    }

    @Transactional
    public void markFailed(
            UUID eventId,
            String workerId,
            String errorMessage,
            int maxAttempts
    ) {

        OutboxEvent event = getOwnedEvent(eventId, workerId);

        event.setLastError(errorMessage);

        event.setClaimedBy(null);
        event.setLockedUntil(null);

        if (event.getAttempts() >= maxAttempts) {

            event.setStatus(OutboxStatus.FAILED);
            event.setNextAttemptAt(null);

        } else {

            event.setStatus(OutboxStatus.PENDING);

            // Exponential backoff: 2, 4, 8, 16... seconds.
            long delaySeconds = Math.min(
                    300L,
                    1L << Math.min(event.getAttempts(), 8)
            );

            event.setNextAttemptAt(
                    Instant.now().plusSeconds(delaySeconds)
            );
        }
        meterRegistry.counter(
                "shinobiverse.outbox.publish.failures"
        ).increment();
    }

    private OutboxEvent getOwnedEvent(UUID eventId, String workerId) {

        OutboxEvent event = outboxEventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Outbox event not found: " + eventId
                        ));

        if (event.getStatus() != OutboxStatus.PROCESSING
                || !workerId.equals(event.getClaimedBy())) {

            throw new IllegalStateException(
                    "Publisher no longer owns outbox event: " + eventId
            );
        }

        return event;
    }
}