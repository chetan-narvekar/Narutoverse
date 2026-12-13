package com.shinobiverse.mission_service.service.kafka;

import com.shinobiverse.mission_service.dto.event.MissionCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class MissionCompletedEventListener {

    private final MissionEventProducer missionEventProducer;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMissionCompleted(MissionCompletedEvent event) {

        log.info(
                "Mission transaction committed. Publishing event for mission: {}",
                event.missionId()
        );

        missionEventProducer.publishMissionCompletedEvent(event);
    }
}