package com.shinobiverse.shinobi_service.controller;

import com.shinobiverse.shinobi_service.config.ShinobiFeatureProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/shinobis")
@RequiredArgsConstructor
public class ShinobiConfigDemoController {

    private final ShinobiFeatureProperties featureProperties;

    @GetMapping("/config-demo")
    public Map<String, String> getConfigMessage() {
        return Map.of("message", featureProperties.getMessage());
    }
}