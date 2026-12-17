package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.service.impl.OutboxPublishingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {

    private final OutboxPublishingService outboxPublishingService;

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        log.debug("Checking for pending outbox events");

        outboxPublishingService.publishPendingEvents();
    }
}