package com.shinobiverse.team_service.service.impl;


import com.shinobiverse.team_service.dto.request.AddTeamMemberRequest;
import com.shinobiverse.team_service.dto.request.ChangeTeamLeaderRequest;
import com.shinobiverse.team_service.dto.request.CreateTeamRequest;
import com.shinobiverse.team_service.dto.request.UpdateTeamRequest;
import com.shinobiverse.team_service.dto.response.TeamMemberResponse;
import com.shinobiverse.team_service.dto.response.TeamResponse;
import com.shinobiverse.team_service.dto.response.TeamSummaryResponse;
import com.shinobiverse.team_service.entity.Team;
import com.shinobiverse.team_service.entity.TeamMember;
import com.shinobiverse.team_service.enums.TeamStatus;
import com.shinobiverse.team_service.exception.BusinessRuleViolationException;
import com.shinobiverse.team_service.exception.DuplicateResourceException;
import com.shinobiverse.team_service.exception.ResourceNotFoundException;
import com.shinobiverse.team_service.mapper.TeamMapper;
import com.shinobiverse.team_service.repository.TeamRepository;
import com.shinobiverse.team_service.service.TeamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TeamCommandService teamCommandService;
    private final ShinobiLookupService shinobiLookupService;
    private final TeamMapper teamMapper;

    @Override
    public TeamResponse createTeam(CreateTeamRequest request) {

        log.info("Creating team: {}", request.name());

        // Validate the leader with Shinobi Service first.
        shinobiLookupService.getShinobi(request.leaderShinobiId());

        Team team = teamCommandService.createTeam(request);

        log.info("Team created successfully with ID: {}", team.getId());

        return teamMapper.toResponse(team);
    }

    @Override
    public TeamMemberResponse addMember(
            UUID teamId,
            AddTeamMemberRequest request
    ) {

        log.info(
                "Adding Shinobi {} to team {}",
                request.shinobiId(),
                teamId
        );

        // Validate the Shinobi before starting the database transaction.
        shinobiLookupService.getShinobi(request.shinobiId());

        Team team = teamCommandService.addMember(
                teamId,
                request.shinobiId()
        );

        TeamMember member = team.getMembers()
                .stream()
                .filter(existing ->
                        existing.getShinobiId().equals(request.shinobiId())
                                && existing.isActive()
                )
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Created active membership could not be found"
                ));

        log.info("Shinobi added successfully to team {}", teamId);

        return teamMapper.toMemberResponse(member);
    }

    @Override
    public void removeMember(UUID teamId, UUID shinobiId) {

        log.info(
                "Removing Shinobi {} from team {}",
                shinobiId,
                teamId
        );

        teamCommandService.removeMember(teamId, shinobiId);

        log.info("Shinobi removed successfully from team {}", teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getTeam(UUID teamId) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        return teamMapper.toResponse(team);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamSummaryResponse> getAllTeams() {

        return teamRepository.findAll()
                .stream()
                .map(teamMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamSummaryResponse> getTeamsByVillage(String village) {

        return teamRepository.findWithMembersByVillageIgnoreCase(village)
                .stream()
                .map(teamMapper::toSummaryResponse)
                .toList();
    }

    @Override
    public TeamResponse updateTeam(
            UUID teamId,
            UpdateTeamRequest request
    ) {
        Team team = teamCommandService.updateTeam(teamId, request);
        return teamMapper.toResponse(team);
    }

    @Override
    public TeamResponse changeTeamLeader(
            UUID teamId,
            ChangeTeamLeaderRequest request
    ) {
        Team team = teamCommandService.changeTeamLeader(
                teamId,
                request.newLeaderShinobiId()
        );

        return teamMapper.toResponse(team);
    }

    @Override
    public void disbandTeam(UUID teamId) {
        teamCommandService.disbandTeam(teamId);
    }
}