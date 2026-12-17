package com.shinobiverse.mission_service.repository;

import com.shinobiverse.mission_service.entity.OutboxEvent;
import com.shinobiverse.mission_service.enums.OutboxStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findPendingEvents(OutboxStatus outboxStatus, PageRequest of);
}
