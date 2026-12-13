package com.shinobiverse.mission_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String MISSION_COMPLETED_TOPIC =
            "mission.completed.v1";

    public static final String MISSION_COMPLETED_DLT =
            "mission.completed.v1.DLT";

    @Bean
    public NewTopic missionCompletedTopic() {
        return TopicBuilder.name(MISSION_COMPLETED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic missionCompletedDltTopic() {
        return TopicBuilder.name(MISSION_COMPLETED_DLT)
                .partitions(3)
                .replicas(1)
                .build();
    }

}