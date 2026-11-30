/*
 * @ (#) KafkaEventProducer.java       1.0     11/24/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.mq;
/*
 * @author: Luong Tan Dat
 * @date: 11/24/2026
 */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "KAFKA-EVENT-PRODUCER")
public class KafkaEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendAndAwaitAck(String topic, String key, Object message) throws Exception {
        kafkaTemplate.send(topic, key, message).get(5, TimeUnit.SECONDS);
    }

    public void sendAsync(String topic, String key, Object message) {
        try {
            kafkaTemplate.send(topic, key, message).whenComplete((result, exception) -> {
                if (exception != null) {
                    log.error("send to {} failed, key={}", topic, key, exception);
                }
            });
        } catch (RuntimeException e) {
            log.error("send to {} failed, key={}", topic, key, e);
        }
    }
}
