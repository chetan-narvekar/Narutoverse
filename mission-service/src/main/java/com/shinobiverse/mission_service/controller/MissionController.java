package com.shinobiverse.mission_service.controller;

import com.shinobiverse.mission_service.dto.request.CreateMissionRequest;
import com.shinobiverse.mission_service.dto.response.MissionResponse;
import com.shinobiverse.mission_service.service.MissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/missions")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;

    @PostMapping
    public ResponseEntity<MissionResponse> create(
            @Valid @RequestBody CreateMissionRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(missionService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionResponse> getById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                missionService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<MissionResponse>> getAll() {

        return ResponseEntity.ok(
                missionService.getAll()
        );
    }
}
