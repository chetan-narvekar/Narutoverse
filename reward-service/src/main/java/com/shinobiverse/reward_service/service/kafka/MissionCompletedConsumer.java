package com.shinobiverse.reward_service.service.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.shinobiverse.reward_service.event.MissionCompletedEvent;
import com.shinobiverse.reward_service.service.RewardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MissionCompletedConsumer {

    private final ObjectMapper objectMapper;
    private final RewardService rewardService;

    @KafkaListener(
            topics = "mission.completed.v1",
            groupId = "reward-service"
    )
    public void consume(String message) {

        try {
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

            throw new IllegalStateException(
                    "Mission completed event processing failed",
                    exception
            );
        }
    }
}