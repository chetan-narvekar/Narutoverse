package com.shinobiverse.team_service.service;


import com.shinobiverse.team_service.dto.request.AddTeamMemberRequest;
import com.shinobiverse.team_service.dto.request.ChangeTeamLeaderRequest;
import com.shinobiverse.team_service.dto.request.CreateTeamRequest;
import com.shinobiverse.team_service.dto.request.UpdateTeamRequest;
import com.shinobiverse.team_service.dto.response.TeamMemberResponse;
import com.shinobiverse.team_service.dto.response.TeamResponse;
import com.shinobiverse.team_service.dto.response.TeamSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface TeamService {

    TeamResponse createTeam(CreateTeamRequest request);

    TeamMemberResponse addMember(
            UUID teamId,
            AddTeamMemberRequest request
    );

    void removeMember(UUID teamId, UUID shinobiId);

    TeamResponse getTeam(UUID teamId);

    List<TeamSummaryResponse> getAllTeams();

    List<TeamSummaryResponse> getTeamsByVillage(String village);

    TeamResponse updateTeam(
            UUID teamId,
            UpdateTeamRequest request
    );

    TeamResponse changeTeamLeader(
            UUID teamId,
            ChangeTeamLeaderRequest request
    );

    void disbandTeam(UUID teamId);
}