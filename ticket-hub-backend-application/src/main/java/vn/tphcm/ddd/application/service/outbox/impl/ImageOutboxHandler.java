/*
 * @ (#) ImageOutboxHandler.java       1.0     11/24/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.outbox.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/24/2026
 */

import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.application.service.outbox.OutboxHandler;
import vn.tphcm.ddd.domain.model.OutboxEvent;
import vn.tphcm.ddd.infrastructure.config.kafka.KafkaTopicConfig;
import vn.tphcm.ddd.infrastructure.mq.KafkaEventProducer;
import vn.tphcm.ddd.infrastructure.mq.image.ImageProcessMQMessage;

@Component
@RequiredArgsConstructor
public class ImageOutboxHandler implements OutboxHandler {
    public static final String EVENT_TYPE = "PROCESS_IMAGE";

    private final KafkaEventProducer kafkaEventProducer;

    @Override
    public String eventType() {
        return EVENT_TYPE;
    }

    @Override
    public void publish(OutboxEvent event) {
        try {
            ImageProcessMQMessage message = JSON.parseObject(event.getPayload(), ImageProcessMQMessage.class);
            kafkaEventProducer.sendAndAwaitAck(KafkaTopicConfig.IMAGE_PROCESS_TOPIC, message.getOwnerId(), message);
        } catch (Exception e) {
            throw new IllegalStateException("Publish image event failed: " + event.getId(), e);
        }
    }
}
