package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.dto.response.ShinobiClientResponse;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShinobiRateLimitService {

    private final ShinobiLookupService shinobiLookupService;

    @RateLimiter(name = "shinobiLookup")
    public ShinobiClientResponse getShinobiById(UUID id, String authorization) {

        log.info("Rate limiter check for Shinobi ID: {}", id);

        return shinobiLookupService.getShinobiById(id, authorization);
    }
}