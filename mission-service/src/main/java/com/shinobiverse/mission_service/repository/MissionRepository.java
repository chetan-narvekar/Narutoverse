package com.shinobiverse.mission_service.repository;


import com.shinobiverse.mission_service.entity.Mission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MissionRepository
        extends JpaRepository<Mission, UUID> {
}
