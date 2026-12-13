package com.shinobiverse.team_service.controller;

import com.shinobiverse.team_service.dto.request.AddTeamMemberRequest;
import com.shinobiverse.team_service.dto.request.ChangeTeamLeaderRequest;
import com.shinobiverse.team_service.dto.request.CreateTeamRequest;
import com.shinobiverse.team_service.dto.request.UpdateTeamRequest;
import com.shinobiverse.team_service.dto.response.TeamMemberResponse;
import com.shinobiverse.team_service.dto.response.TeamResponse;
import com.shinobiverse.team_service.dto.response.TeamSummaryResponse;
import com.shinobiverse.team_service.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(
            @Valid @RequestBody CreateTeamRequest request
    ) {
        TeamResponse response = teamService.createTeam(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<TeamSummaryResponse>> getAllTeams() {

        return ResponseEntity.ok(teamService.getAllTeams());
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TeamResponse> getTeam(
            @PathVariable UUID teamId
    ) {
        return ResponseEntity.ok(teamService.getTeam(teamId));
    }

    @GetMapping("/village/{village}")
    public ResponseEntity<List<TeamSummaryResponse>> getTeamsByVillage(
            @PathVariable String village
    ) {
        return ResponseEntity.ok(
                teamService.getTeamsByVillage(village)
        );
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<TeamMemberResponse> addMember(
            @PathVariable UUID teamId,
            @Valid @RequestBody AddTeamMemberRequest request
    ) {
        TeamMemberResponse response =
                teamService.addMember(teamId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping("/{teamId}/members/{shinobiId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID teamId,
            @PathVariable UUID shinobiId
    ) {
        teamService.removeMember(teamId, shinobiId);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{teamId}")
    public ResponseEntity<TeamResponse> updateTeam(
            @PathVariable UUID teamId,
            @Valid @RequestBody UpdateTeamRequest request
    ) {
        return ResponseEntity.ok(
                teamService.updateTeam(teamId, request)
        );
    }

    @PutMapping("/{teamId}/leader")
    public ResponseEntity<TeamResponse> changeTeamLeader(
            @PathVariable UUID teamId,
            @Valid @RequestBody ChangeTeamLeaderRequest request
    ) {
        return ResponseEntity.ok(
                teamService.changeTeamLeader(teamId, request)
        );
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> disbandTeam(
            @PathVariable UUID teamId
    ) {
        teamService.disbandTeam(teamId);
        return ResponseEntity.noContent().build();
    }
}