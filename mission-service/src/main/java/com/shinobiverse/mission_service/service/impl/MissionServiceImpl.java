package com.shinobiverse.mission_service.service.impl;

import com.shinobiverse.mission_service.dto.event.MissionCompletedEvent;
import com.shinobiverse.mission_service.dto.request.CreateMissionRequest;
import com.shinobiverse.mission_service.dto.response.MissionResponse;
import com.shinobiverse.mission_service.dto.response.ShinobiClientResponse;
import com.shinobiverse.mission_service.entity.Mission;
import com.shinobiverse.mission_service.enums.MissionStatus;
import com.shinobiverse.mission_service.exception.ResourceNotFoundException;
import com.shinobiverse.mission_service.repository.MissionRepository;
import com.shinobiverse.mission_service.security.CurrentJwtProvider;
import com.shinobiverse.mission_service.service.MissionService;
import com.shinobiverse.mission_service.service.OutboxService;
import com.shinobiverse.mission_service.service.ShinobiRateLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MissionServiceImpl implements MissionService {

    private final MissionRepository missionRepository;
    private final ShinobiRateLimitService shinobiRateLimitService;
    private final CurrentJwtProvider currentJwtProvider;
    private final OutboxService outboxService;

    @Override
    public MissionResponse create(CreateMissionRequest request) {

        log.info("Creating mission: {}", request.title());
        String authorization = currentJwtProvider.getAuthorizationHeader();
        ShinobiClientResponse shinobi =
                shinobiRateLimitService.getShinobiById(
                        request.assignedShinobiId(), authorization
                );

        // Step 2: Create mission
        Mission mission = new Mission();

        mission.setTitle(request.title());
        mission.setDescription(request.description());
        mission.setRank(request.rank());
        mission.setStatus(MissionStatus.ASSIGNED);
        mission.setAssignedShinobiId(shinobi.id());
        mission.setReward(request.reward());

        // Step 3: Save mission
        Mission savedMission = missionRepository.save(mission);

        log.info(
                "Mission assigned to shinobi: {}",
                shinobi.name()
        );

        return mapToResponse(savedMission);
    }

    @Override
    public MissionResponse getById(UUID id) {

        Mission mission = missionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Mission not found with ID: " + id
                        ));

        return mapToResponse(mission);
    }

    @Override
    public List<MissionResponse> getAll() {

        return missionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private MissionResponse mapToResponse(Mission mission) {

        return new MissionResponse(
                mission.getId(),
                mission.getTitle(),
                mission.getDescription(),
                mission.getRank(),
                mission.getStatus(),
                mission.getAssignedShinobiId(),
                mission.getReward()
        );
    }

    @Override
    @Transactional
    public MissionResponse completeMission(UUID id) {

        log.info("Completing mission: {}", id);

        Mission mission = missionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Mission not found with ID: " + id
                        ));

        // Prevent completing an already completed mission
        if (mission.getStatus() == MissionStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Mission is already completed"
            );
        }

        // Only assigned or in-progress missions can be completed
        if (mission.getStatus() != MissionStatus.ASSIGNED
                && mission.getStatus() != MissionStatus.IN_PROGRESS) {

            throw new IllegalStateException(
                    "Only assigned or in-progress missions can be completed"
            );
        }

        // Ensure a Shinobi is assigned
        if (mission.getAssignedShinobiId() == null) {
            throw new IllegalStateException(
                    "Cannot complete a mission without an assigned Shinobi"
            );
        }

        mission.setStatus(MissionStatus.COMPLETED);

        Mission completedMission = missionRepository.save(mission);

        // Create the Kafka event contract
        MissionCompletedEvent event = new MissionCompletedEvent(
                UUID.randomUUID(),
                completedMission.getId(),
                completedMission.getAssignedShinobiId(),
                completedMission.getReward(),
                Instant.now()
        );

        outboxService.saveMissionCompletedEvent(event);
        log.info(
                "Mission completed successfully: {}",
                completedMission.getId()
        );

        return mapToResponse(completedMission);
    }
}
