package com.shinobiverse.team_service.service.impl;

import com.shinobiverse.team_service.dto.request.CreateTeamRequest;
import com.shinobiverse.team_service.dto.request.UpdateTeamRequest;
import com.shinobiverse.team_service.entity.Team;
import com.shinobiverse.team_service.entity.TeamMember;
import com.shinobiverse.team_service.enums.TeamRole;
import com.shinobiverse.team_service.enums.TeamStatus;
import com.shinobiverse.team_service.exception.BusinessRuleViolationException;
import com.shinobiverse.team_service.exception.DuplicateResourceException;
import com.shinobiverse.team_service.exception.ResourceNotFoundException;
import com.shinobiverse.team_service.mapper.TeamMapper;
import com.shinobiverse.team_service.repository.TeamMemberRepository;
import com.shinobiverse.team_service.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamCommandService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamMapper teamMapper;

    @Transactional
    public Team createTeam(CreateTeamRequest request) {

        if (teamRepository.existsByName(request.name())) {
            throw new DuplicateResourceException(
                    "Team already exists with name: " + request.name()
            );
        }

        Team team = Team.builder()
                .name(request.name())
                .village(request.village())
                .description(request.description())
                .rank(request.rank())
                .status(TeamStatus.ACTIVE)
                .leaderShinobiId(request.leaderShinobiId())
                .build();

        TeamMember leader = TeamMember.builder()
                .shinobiId(request.leaderShinobiId())
                .role(TeamRole.LEADER)
                .build();

        team.addMember(leader);

        try {
            return teamRepository.saveAndFlush(team);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateResourceException(
                    "Team name or leader membership already exists"
            );
        }
    }

    @Transactional
    public Team addMember(UUID teamId, UUID shinobiId) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Cannot add members to an inactive team"
            );
        }

        if (teamMemberRepository.existsByShinobiIdAndLeftAtIsNull(shinobiId)) {
            throw new DuplicateResourceException(
                    "Shinobi already belongs to an active team"
            );
        }

        TeamMember member = TeamMember.builder()
                .shinobiId(shinobiId)
                .role(TeamRole.MEMBER)
                .build();

        team.addMember(member);

        try {
            return teamRepository.saveAndFlush(team);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateResourceException(
                    "Shinobi is already assigned to a team"
            );
        }
    }

    @Transactional
    public void removeMember(UUID teamId, UUID shinobiId) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        TeamMember member = teamMemberRepository
                .findByTeamIdAndShinobiIdAndLeftAtIsNull(teamId, shinobiId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active team membership not found"
                ));

        if (member.getRole() == TeamRole.LEADER
                || team.getLeaderShinobiId().equals(shinobiId)) {

            throw new BusinessRuleViolationException(
                    "The team leader cannot be removed from the team"
            );
        }

        team.removeMember(member);

        teamRepository.save(team);
    }

    @Transactional
    public Team updateTeam(UUID teamId, UpdateTeamRequest request) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Cannot update an inactive or disbanded team"
            );
        }

        teamRepository.findByName(request.name())
                .filter(existing -> !existing.getId().equals(teamId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Another team already uses this name"
                    );
                });

        team.setName(request.name());
        team.setVillage(request.village());
        team.setDescription(request.description());
        team.setRank(request.rank());

        return teamRepository.save(team);
    }

    @Transactional
    public Team changeTeamLeader(UUID teamId, UUID newLeaderShinobiId) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Cannot change leader of an inactive team"
            );
        }

        if (team.getLeaderShinobiId().equals(newLeaderShinobiId)) {
            throw new BusinessRuleViolationException(
                    "This Shinobi is already the team leader"
            );
        }

        TeamMember newLeader = teamMemberRepository
                .findByTeamIdAndShinobiIdAndLeftAtIsNull(
                        teamId,
                        newLeaderShinobiId
                )
                .orElseThrow(() -> new BusinessRuleViolationException(
                        "New leader must already be an active team member"
                ));

        TeamMember currentLeader = teamMemberRepository
                .findByTeamIdAndRoleAndLeftAtIsNull(
                        teamId,
                        TeamRole.LEADER
                )
                .orElseThrow(() -> new IllegalStateException(
                        "Current team leader membership is missing"
                ));

        currentLeader.setRole(TeamRole.MEMBER);
        newLeader.setRole(TeamRole.LEADER);

        team.setLeaderShinobiId(newLeaderShinobiId);

        return teamRepository.save(team);
    }

    @Transactional
    public void disbandTeam(UUID teamId) {

        Team team = teamRepository.findWithMembersById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team not found with ID: " + teamId
                ));

        if (team.getStatus() == TeamStatus.DISBANDED) {
            throw new BusinessRuleViolationException(
                    "Team is already disbanded"
            );
        }

        team.getMembers()
                .stream()
                .filter(TeamMember::isActive)
                .forEach(TeamMember::leave);

        team.setStatus(TeamStatus.DISBANDED);

        teamRepository.save(team);
    }
}