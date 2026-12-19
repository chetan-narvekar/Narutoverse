package com.shinobiverse.mission_service.metrics;

import com.shinobiverse.mission_service.enums.OutboxStatus;
import com.shinobiverse.mission_service.repository.OutboxEventRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxMetrics {

    private final MeterRegistry meterRegistry;
    private final OutboxEventRepository outboxEventRepository;

    private final AtomicLong pendingEvents = new AtomicLong();
    private final AtomicLong processingEvents = new AtomicLong();
    private final AtomicLong failedEvents = new AtomicLong();

    @PostConstruct
    public void registerMetrics() {
        meterRegistry.gauge(
                "shinobiverse.outbox.pending",
                pendingEvents
        );

        meterRegistry.gauge(
                "shinobiverse.outbox.processing",
                processingEvents
        );

        meterRegistry.gauge(
                "shinobiverse.outbox.failed",
                failedEvents
        );

        refreshOutboxCounts();
    }

    @Scheduled(fixedDelay = 10000)
    public void refreshOutboxCounts() {
        try {
            pendingEvents.set(
                    outboxEventRepository.countByStatus(OutboxStatus.PENDING)
            );

            processingEvents.set(
                    outboxEventRepository.countByStatus(OutboxStatus.PROCESSING)
            );

            failedEvents.set(
                    outboxEventRepository.countByStatus(OutboxStatus.FAILED)
            );

        } catch (Exception exception) {
            log.error("Failed to refresh outbox metrics", exception);
        }
    }
}