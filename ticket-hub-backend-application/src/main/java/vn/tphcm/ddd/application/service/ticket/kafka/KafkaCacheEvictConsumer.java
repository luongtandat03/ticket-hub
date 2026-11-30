/*
 * @ (#) KafkaCacheEvictConsumer.java       1.0     11/25/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.ticket.kafka;
/*
 * @author: Luong Tan Dat
 * @date: 11/25/2026
 */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.application.service.ticket.cache.TicketAppCacheService;
import vn.tphcm.ddd.infrastructure.config.kafka.KafkaTopicConfig;
import vn.tphcm.ddd.infrastructure.mq.cache.CacheEvictMQMessage;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaCacheEvictConsumer {
    private final TicketAppCacheService ticketAppCacheService;

    @KafkaListener(topics = KafkaTopicConfig.CACHE_EVICT_TOPIC,
            groupId = "cache-evict-#{T(java.util.UUID).randomUUID()}",
            properties = "auto.offset.reset=latest")
    public void evict(CacheEvictMQMessage message) {
        if (TicketAppCacheService.TICKET_LIST.equals(message.getCache())) {
            ticketAppCacheService.evictLocal(Integer.valueOf(message.getKey()));
            log.info("[CACHE] dropped local ticket list, status {}", message.getKey());
        }
    }
}
