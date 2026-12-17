package com.shinobiverse.mission_service.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shinobiverse.mission_service.config.KafkaTopicConfig;
import com.shinobiverse.mission_service.dto.event.MissionCompletedEvent;
import com.shinobiverse.mission_service.entity.OutboxEvent;
import com.shinobiverse.mission_service.enums.OutboxStatus;
import com.shinobiverse.mission_service.repository.OutboxEventRepository;
import com.shinobiverse.mission_service.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxServiceImpl implements OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void saveMissionCompletedEvent(MissionCompletedEvent event) {

        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateType("MISSION")
                    .aggregateId(event.missionId())
                    .eventType("MISSION_COMPLETED")
                    .topic(KafkaTopicConfig.MISSION_COMPLETED_TOPIC)
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .attempts(0)
                    .build();

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Failed to serialize mission completed event",
                    exception
            );
        }
    }
}