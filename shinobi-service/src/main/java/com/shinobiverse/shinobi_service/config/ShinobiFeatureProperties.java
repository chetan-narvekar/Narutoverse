package com.shinobiverse.shinobi_service.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Component
@RefreshScope
@Getter
public class ShinobiFeatureProperties {

    @Value("${shinobi.feature.message:Default Shinobi message}")
    private String message;
}