package com.shinobiverse.reward_service.controller;

import com.shinobiverse.reward_service.dto.respone.RewardBalanceResponse;
import com.shinobiverse.reward_service.dto.respone.RewardHistoryResponse;
import com.shinobiverse.reward_service.dto.respone.RewardResponse;
import com.shinobiverse.reward_service.service.RewardService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@PreAuthorize("hasAuthority('SCOPE_reward:read')")
@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
@Validated
public class RewardController {

    private final RewardService rewardService;

    // Get paginated reward history for a Shinobi
    @GetMapping("/shinobis/{shinobiId}")
    public ResponseEntity<RewardHistoryResponse> getRewardsByShinobi(
            @PathVariable UUID shinobiId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size
    ) {
        return ResponseEntity.ok(
                rewardService.getRewardsByShinobi(shinobiId, page, size)
        );
    }

    // Get reward details by ID
    @GetMapping("/{rewardId}")
    public ResponseEntity<RewardResponse> getRewardById(
            @PathVariable UUID rewardId
    ) {
        return ResponseEntity.ok(
                rewardService.getRewardById(rewardId)
        );
    }

    // Get total reward balance for a Shinobi
    @GetMapping("/shinobis/{shinobiId}/balance")
    public ResponseEntity<RewardBalanceResponse> getRewardBalance(
            @PathVariable UUID shinobiId
    ) {
        return ResponseEntity.ok(
                rewardService.getRewardBalance(shinobiId)
        );
    }
}