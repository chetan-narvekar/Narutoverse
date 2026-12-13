package com.shinobiverse.team_service.repository;

import com.shinobiverse.team_service.entity.Team;
import com.shinobiverse.team_service.enums.TeamStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamRepository extends JpaRepository<Team, UUID> {

    Optional<Team> findByName(String name);

    boolean existsByName(String name);

    @EntityGraph(attributePaths = "members")
    Optional<Team> findWithMembersById(UUID id);

    @Override
    @EntityGraph(attributePaths = "members")
    List<Team> findAll();

    @EntityGraph(attributePaths = "members")
    List<Team> findWithMembersByVillageIgnoreCase(String village);

    List<Team> findByVillageIgnoreCaseAndStatus(
            String village,
            TeamStatus status
    );

    List<Team> findByStatus(TeamStatus status);
}