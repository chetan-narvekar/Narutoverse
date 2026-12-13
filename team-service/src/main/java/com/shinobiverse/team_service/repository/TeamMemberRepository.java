package com.shinobiverse.team_service.repository;

import com.shinobiverse.team_service.entity.TeamMember;
import com.shinobiverse.team_service.enums.TeamRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, UUID> {

    List<TeamMember> findByTeamId(UUID teamId);

    Optional<TeamMember> findByTeamIdAndShinobiId(
            UUID teamId,
            UUID shinobiId
    );

    boolean existsByTeamIdAndShinobiId(
            UUID teamId,
            UUID shinobiId
    );

    boolean existsByShinobiId(UUID shinobiId);

    List<TeamMember> findByShinobiId(UUID shinobiId);

    long countByTeamId(UUID teamId);

    Optional<TeamMember> findByTeamIdAndRole(
            UUID teamId,
            TeamRole role
    );

    void deleteByTeamIdAndShinobiId(UUID teamId, UUID shinobiId);

    boolean existsByShinobiIdAndLeftAtIsNull(UUID shinobiId);

    Optional<TeamMember> findByTeamIdAndShinobiIdAndLeftAtIsNull(
            UUID teamId,
            UUID shinobiId
    );

    List<TeamMember> findByTeamIdAndLeftAtIsNull(UUID teamId);

    Optional<TeamMember> findByTeamIdAndRoleAndLeftAtIsNull(
            UUID teamId,
            TeamRole role
    );

    long countByTeamIdAndLeftAtIsNull(UUID teamId);
}