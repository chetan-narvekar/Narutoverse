package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.dto.event.MissionCompletedEvent;

public interface OutboxService {

    void saveMissionCompletedEvent(MissionCompletedEvent event);
}