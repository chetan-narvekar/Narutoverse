package com.shinobiverse.mission_service.client;

import com.shinobiverse.mission_service.exception.ResourceNotFoundException;
import com.shinobiverse.mission_service.exception.ShinobiServiceUnavailableException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ShinobiClientFallbackFactory
        implements FallbackFactory<ShinobiClient> {

    @Override
    public ShinobiClient create(Throwable cause) {

        return( id , authorization)-> {

            if (cause instanceof FeignException.NotFound) {
                throw new ResourceNotFoundException(
                        "Shinobi not found with ID: " + id
                );
            }

            if (cause instanceof CallNotPermittedException exception) {
                throw exception;
            }

            log.error(
                    "Shinobi Service communication failed",
                    cause
            );

            throw new ShinobiServiceUnavailableException(
                    "Shinobi Service is currently unavailable"
            );
        };
    }
}
