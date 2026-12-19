package com.shinobiverse.mission_service.dto.event;

import java.util.UUID;

public record ClaimedOutboxEvent(
        UUID id,
        UUID aggregateId,
        String topic,
        String payload,
        int attempts,
        String correlationId,
        String traceParent,
        String traceState
) {
}