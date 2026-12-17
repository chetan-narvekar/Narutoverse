package com.shinobiverse.mission_service.service.impl;

import com.shinobiverse.mission_service.dto.event.ClaimedOutboxEvent;
import com.shinobiverse.mission_service.service.OutboxClaimService;
import com.shinobiverse.mission_service.service.OutboxStateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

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

        try {

            kafkaTemplate.send(
                    event.topic(),
                    event.aggregateId().toString(),
                    event.payload()
            ).get(10, TimeUnit.SECONDS);

            outboxStateService.markPublished(
                    event.id(),
                    workerId
            );

            log.info(
                    "Outbox event published successfully: {}",
                    event.id()
            );

        } catch (Exception exception) {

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
}