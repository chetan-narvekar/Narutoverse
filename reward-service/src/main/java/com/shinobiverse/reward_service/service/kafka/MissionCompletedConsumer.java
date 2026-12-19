package com.shinobiverse.reward_service.service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.shinobiverse.reward_service.event.MissionCompletedEvent;
import com.shinobiverse.reward_service.service.RewardService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class MissionCompletedConsumer {

    private final ObjectMapper objectMapper;
    private final RewardService rewardService;
    private final MeterRegistry meterRegistry;

    @KafkaListener(
            topics = "mission.completed.v1",
            groupId = "reward-service"
    )
    public void consume(ConsumerRecord<String, String> record) {

        Header header = record.headers().lastHeader("X-Correlation-ID");

        String correlationId = header != null
                ? new String(header.value(), StandardCharsets.UTF_8)
                : null;
        try {
            if (correlationId != null && !correlationId.isBlank()) {
                MDC.put("correlationId", correlationId);
            }

            String message = record.value();

            log.info("Received MissionCompletedEvent: {}", message);

            MissionCompletedEvent event =
                    objectMapper.readValue(
                            message,
                            MissionCompletedEvent.class
                    );
            rewardService.processMissionCompleted(event);

            log.info(
                    "Successfully processed reward for mission: {}",
                    event.missionId()
            );

        } catch (Exception exception) {
            log.error("Failed to process mission completed event", exception);
            meterRegistry.counter("shinobiverse.kafka.processing.failures").increment();
            throw new IllegalStateException(
                    "Mission completed event processing failed",
                    exception
            );
        } finally {
            MDC.remove("correlationId");
        }

    }
}