package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.client.ShinobiClient;
import com.shinobiverse.mission_service.dto.response.ShinobiClientResponse;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShinobiLookupService {

    private final ShinobiBulkheadService shinobiBulkheadService;

    @Retry(name = "shinobiLookup")
    public ShinobiClientResponse getShinobiById(UUID id, String authorization) {

        log.info("Fetching shinobi details for ID: {}", id);

        return shinobiBulkheadService.getShinobiById(id, authorization);
    }
}