package com.shinobiverse.mission_service.client;


import com.shinobiverse.mission_service.dto.response.ShinobiClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(
        name = "shinobi-service",
        fallbackFactory = ShinobiClientFallbackFactory.class
)
public interface ShinobiClient {

    @GetMapping("/api/shinobis/{id}")
    ShinobiClientResponse getShinobiById(
            @PathVariable("id") UUID id,
            @RequestHeader("Authorization") String authorization
    );
}
