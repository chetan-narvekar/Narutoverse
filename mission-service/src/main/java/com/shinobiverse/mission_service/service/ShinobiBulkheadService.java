package com.shinobiverse.mission_service.service;

import com.shinobiverse.mission_service.client.ShinobiClient;
import com.shinobiverse.mission_service.dto.response.ShinobiClientResponse;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShinobiBulkheadService {

    private final ShinobiClient shinobiClient;

    @Bulkhead(
            name = "shinobiService",
            type = Bulkhead.Type.SEMAPHORE
    )
    public ShinobiClientResponse getShinobiById(UUID id, String authorization) {
//  uncomment in case of bulkhead testing
//        try {
//            Thread.sleep(5000);
//        } catch (InterruptedException exception) {
//            Thread.currentThread().interrupt();
//            throw new IllegalStateException("Shinobi lookup interrupted", exception);
//        }
        return shinobiClient.getShinobiById(id, authorization);
    }
}