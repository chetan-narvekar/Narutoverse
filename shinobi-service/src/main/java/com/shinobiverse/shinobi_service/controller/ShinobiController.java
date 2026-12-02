package com.shinobiverse.shinobi_service.controller;

import com.shinobiverse.shinobi_service.dto.request.CreateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.request.UpdateShinobiRequest;
import com.shinobiverse.shinobi_service.dto.response.ShinobiResponse;
import com.shinobiverse.shinobi_service.service.ShinobiService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shinobis")
public class ShinobiController {

    private final ShinobiService shinobiService;

    public ShinobiController(ShinobiService shinobiService) {
        this.shinobiService = shinobiService;
    }

    @PreAuthorize("hasAuthority('SCOPE_shinobi:write')")
    @PostMapping
    public ResponseEntity<ShinobiResponse> create(
            @Valid @RequestBody CreateShinobiRequest request) {

        ShinobiResponse response = shinobiService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PreAuthorize("hasAuthority('SCOPE_shinobi:read')")
    @GetMapping("/{id}")
    public ResponseEntity<ShinobiResponse> getById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                shinobiService.getById(id)
        );
    }

    @PreAuthorize("hasAuthority('SCOPE_shinobi:read')")
    @GetMapping
    public ResponseEntity<List<ShinobiResponse>> getAll() {

        return ResponseEntity.ok(
                shinobiService.getAll()
        );
    }

    @PreAuthorize("hasAuthority('SCOPE_shinobi:write')")
    @PutMapping("/{id}")
    public ResponseEntity<ShinobiResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateShinobiRequest request) {

        return ResponseEntity.ok(
                shinobiService.update(id, request)
        );
    }

    @PreAuthorize("hasAuthority('SCOPE_shinobi:write')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id) {

        shinobiService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
