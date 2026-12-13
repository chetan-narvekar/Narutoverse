package com.shinobiverse.reward_service.service;


import com.shinobiverse.reward_service.event.MissionCompletedEvent;

public interface RewardService {

    void processMissionCompleted(MissionCompletedEvent event);
}