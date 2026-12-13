package com.shinobiverse.team_service.feign;

import com.shinobiverse.team_service.dto.response.ShinobiClientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "shinobi-service")
public interface ShinobiClient {

    @GetMapping("/api/shinobis/{id}")
    ShinobiClientResponse getShinobiById(
            @PathVariable("id") UUID id,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    );
}