/*
 * @ (#) KafkaTopicConfig.java       1.0     9/13/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.config.kafka;
/*
 * @author: Luong Tan Dat
 * @date: 9/13/2026
 */

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;

@Configuration
public class KafkaTopicConfig {
    public static final String ORDER_PLACE_TOPIC = "order-place-topic";
    public static final String ORDER_CANCEL_TOPIC = "order-cancel-topic";
    public static final String EMAIL_TOPIC = "email-topic";
    public static final String IMAGE_PROCESS_TOPIC = "image-process-topic";
    public static final String CACHE_EVICT_TOPIC = "cache-evict-topic";
    public static final String EXPORT_TOPIC = "export-topic";

    @Bean
    public NewTopic orderPlaceTopic() {
        return TopicBuilder.name(ORDER_PLACE_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderCancelTopic() {
        return TopicBuilder.name(ORDER_CANCEL_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic emailTopic() {
        return TopicBuilder.name(EMAIL_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic imageProcessTopic() {
        return TopicBuilder.name(IMAGE_PROCESS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic cacheEvictTopic() {
        return TopicBuilder.name(CACHE_EVICT_TOPIC)
                .partitions(1)
                .replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, String.valueOf(Duration.ofHours(1).toMillis()))
                .build();
    }

    @Bean
    public NewTopic exportTopic() {
        return TopicBuilder.name(EXPORT_TOPIC)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
