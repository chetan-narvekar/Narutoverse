package com.shinobiverse.mission_service.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shinobiverse.mission_service.config.KafkaTopicConfig;
import com.shinobiverse.mission_service.dto.event.MissionCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissionEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishMissionCompletedEvent(
            MissionCompletedEvent event
    ) {
        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    KafkaTopicConfig.MISSION_COMPLETED_TOPIC,
                    event.missionId().toString(),
                    message
            ).whenComplete((result, exception) -> {

                if (exception != null) {
                    log.error(
                            "Failed to publish mission completed event: {}",
                            event.missionId(),
                            exception
                    );
                    return;
                }

                log.info(
                        "Mission event published. Topic: {}, Partition: {}, Offset: {}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            });

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Failed to serialize mission completed event",
                    exception
            );
        }
    }
}