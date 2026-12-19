package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.dto.event.ClaimedOutboxEvent;
import com.shinobiverse.mission_service.entity.OutboxEvent;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {

    private final EntityManager entityManager;

    @Transactional
    public List<ClaimedOutboxEvent> claimBatch(
            String workerId,
            int batchSize,
            Duration leaseDuration
    ) {

        Instant now = Instant.now();

        String sql = """
                SELECT id
                FROM outbox_events
                WHERE
                    (status = 'PENDING'
                     AND (next_attempt_at IS NULL OR next_attempt_at <= :now))
                    OR
                    (status = 'PROCESSING' AND locked_until <= :now)
                ORDER BY created_at ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
                """;

        @SuppressWarnings("unchecked")
        List<Object> rawIds = entityManager.createNativeQuery(sql)
                .setParameter("now", now)
                .setParameter("batchSize", batchSize)
                .getResultList();

        List<UUID> ids = rawIds.stream()
                .map(id -> id instanceof UUID uuid
                        ? uuid
                        : UUID.fromString(id.toString()))
                .toList();

        return ids.stream()
                .map(id -> entityManager.find(OutboxEvent.class, id))
                .map(event -> {

                    event.setStatus(
                            com.shinobiverse.mission_service.enums.OutboxStatus.PROCESSING
                    );

                    event.setClaimedBy(workerId);
                    event.setLockedUntil(now.plus(leaseDuration));
                    event.setAttempts(event.getAttempts() + 1);
                    event.setCorrelationId(event.getCorrelationId());
                    return new ClaimedOutboxEvent(
                            event.getId(),
                            event.getAggregateId(),
                            event.getTopic(),
                            event.getPayload(),
                            event.getAttempts(),
                            event.getCorrelationId(),
                            event.getTraceParent(),
                            event.getTraceState()
                    );
                })
                .toList();
    }
}