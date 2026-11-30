package com.shinobiverse.shinobi_service.service.impl;

import com.shinobiverse.shinobi_service.dto.request.CreateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.request.UpdateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.response.ShinobiResponse;
import com.shinobiverse.shinobi_service.entity.Shinobi;
import com.shinobiverse.shinobi_service.exception.ResourceNotFoundException;
import com.shinobiverse.shinobi_service.repository.ShinobiRepository;
import com.shinobiverse.shinobi_service.service.ShinobiService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ShinobiServiceImpl implements ShinobiService {

    private final ShinobiRepository repository;

    public ShinobiServiceImpl(ShinobiRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public ShinobiResponse create(CreateShinobiRequest request) {

        Shinobi shinobi = new Shinobi();

        shinobi.setName(request.name());
        shinobi.setVillage(request.village());
        shinobi.setRank(request.rank());
        shinobi.setChakraNature(request.chakraNature());
        shinobi.setTeam(request.team());

        Shinobi saved = repository.save(shinobi);

        return mapToResponse(saved);
    }

    @Override
    public ShinobiResponse getById(UUID id) {

        Shinobi shinobi = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shinobi not found with id: " + id
                        ));

        return mapToResponse(shinobi);
    }

    @Override
    public List<ShinobiResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public ShinobiResponse update(
            UUID id,
            UpdateShinobiRequest request) {

        Shinobi shinobi = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shinobi not found with id: " + id
                        ));

        shinobi.setName(request.name());
        shinobi.setVillage(request.village());
        shinobi.setRank(request.rank());
        shinobi.setChakraNature(request.chakraNature());
        shinobi.setTeam(request.team());

        Shinobi updated = repository.save(shinobi);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {

        Shinobi shinobi = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shinobi not found with id: " + id
                        ));

        repository.delete(shinobi);
    }

    private ShinobiResponse mapToResponse(Shinobi shinobi) {

        return new ShinobiResponse(
                shinobi.getId(),
                shinobi.getName(),
                shinobi.getVillage(),
                shinobi.getRank(),
                shinobi.getChakraNature(),
                shinobi.getTeam()
        );
    }
}
