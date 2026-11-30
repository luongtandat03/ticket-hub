/*
 * @ (#) KafkaExportConsumer.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.excel.kafka;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.application.service.excel.ExportExcelService;
import vn.tphcm.ddd.infrastructure.config.kafka.KafkaTopicConfig;
import vn.tphcm.ddd.infrastructure.mq.export.ExportMQMessage;

@Component
@RequiredArgsConstructor
public class KafkaExportConsumer {
    private final ExportExcelService exportExcelService;

    // the topic has one partition: one export at a time across both instances, so two big months never share a heap.
    // One record per poll, and 30 minutes (default 5) before Kafka decides this consumer died and hands the job to the other instance.
    @KafkaListener(topics = KafkaTopicConfig.EXPORT_TOPIC, groupId = "export-consumer-group",
            properties = {"max.poll.records=1", "max.poll.interval.ms=1800000"})
    public void export(ExportMQMessage message) {
        exportExcelService.exportToStorage(message.jobIb(), message.yearMonth());
    }
}
