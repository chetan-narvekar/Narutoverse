package com.shinobiverse.team_service.mapper;

import com.shinobiverse.team_service.dto.response.TeamMemberResponse;
import com.shinobiverse.team_service.dto.response.TeamResponse;
import com.shinobiverse.team_service.dto.response.TeamSummaryResponse;
import com.shinobiverse.team_service.entity.Team;
import com.shinobiverse.team_service.entity.TeamMember;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TeamMapper {

    public TeamResponse toResponse(Team team) {

        List<TeamMemberResponse> members = team.getMembers()
                .stream()
                .map(this::toMemberResponse)
                .toList();

        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getVillage(),
                team.getDescription(),
                team.getRank(),
                team.getStatus(),
                team.getLeaderShinobiId(),
                members,
                team.getCreatedAt(),
                team.getUpdatedAt()
        );
    }

    public TeamMemberResponse toMemberResponse(TeamMember member) {
        return new TeamMemberResponse(
                member.getId(),
                member.getShinobiId(),
                member.getRole(),
                member.getJoinedAt(),
                member.getLeftAt(),
                member.isActive()
        );
    }

    public TeamSummaryResponse toSummaryResponse(Team team) {

        return new TeamSummaryResponse(
                team.getId(),
                team.getName(),
                team.getVillage(),
                team.getRank(),
                team.getStatus(),
                team.getLeaderShinobiId(),
                team.getMembers().size()
        );
    }
}