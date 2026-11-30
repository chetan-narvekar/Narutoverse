package com.shinobiverse.shinobi_service.service;

import com.shinobiverse.shinobi_service.dto.request.CreateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.request.UpdateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.response.ShinobiResponse;

import java.util.List;
import java.util.UUID;

public interface ShinobiService {

    ShinobiResponse create(CreateShinobiRequest request);

    ShinobiResponse getById(UUID id);

    List<ShinobiResponse> getAll();

    ShinobiResponse update(
            UUID id,
            UpdateShinobiRequest request
    );

    void delete(UUID id);
}
