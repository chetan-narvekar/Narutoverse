package com.shinobiverse.team_service.service.impl;

import com.shinobiverse.team_service.dto.response.ShinobiClientResponse;
import com.shinobiverse.team_service.exception.DownstreamServiceException;
import com.shinobiverse.team_service.exception.ResourceNotFoundException;
import com.shinobiverse.team_service.exception.ShinobiServiceUnavailableException;
import com.shinobiverse.team_service.feign.ShinobiClient;
import com.shinobiverse.team_service.security.CurrentJwtProvider;
import feign.FeignException;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShinobiLookupService {

    private final ShinobiClient shinobiClient;
    private final CurrentJwtProvider currentJwtProvider;

    public ShinobiClientResponse getShinobi(UUID shinobiId) {

        String authorization =
                currentJwtProvider.getAuthorizationHeader();

        try {
            return shinobiClient.getShinobiById(
                    shinobiId,
                    authorization
            );

        } catch (FeignException.NotFound exception) {

            throw new ResourceNotFoundException(
                    "Shinobi not found with ID: " + shinobiId
            );

        } catch (RetryableException exception) {

            throw new ShinobiServiceUnavailableException(
                    "Shinobi Service is currently unavailable",
                    exception
            );

        } catch (FeignException exception) {

            if (exception.status() >= 500 || exception.status() == -1) {
                throw new ShinobiServiceUnavailableException(
                        "Shinobi Service is currently unavailable",
                        exception
                );
            }

            throw new DownstreamServiceException(
                    "Shinobi Service rejected the request",
                    exception
            );
        }
    }
}