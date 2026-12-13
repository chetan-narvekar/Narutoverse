package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.dto.request.CreateMissionRequest;
import com.shinobiverse.mission_service.dto.response.MissionResponse;

import java.util.List;
import java.util.UUID;

public interface MissionService {

    MissionResponse create(CreateMissionRequest request);

    MissionResponse getById(UUID id);

    List<MissionResponse> getAll();

    MissionResponse completeMission(UUID id);
}
