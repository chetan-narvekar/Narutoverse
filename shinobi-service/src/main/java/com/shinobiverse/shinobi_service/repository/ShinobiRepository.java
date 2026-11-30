package com.shinobiverse.shinobi_service.repository;

import com.shinobiverse.shinobi_service.entity.Shinobi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShinobiRepository
        extends JpaRepository<Shinobi, UUID> {
}
