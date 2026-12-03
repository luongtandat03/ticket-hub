/*
 * @ (#) ExportExcelServiceImpl.java       1.0     9/25/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.excel.impl;
/*
 * @author: Luong Tan Dat
 * @date: 9/25/2026
 */

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.handler.WriteHandler;
import com.alibaba.excel.write.metadata.WriteSheet;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.ExportJobResponse;
import vn.tphcm.ddd.application.dto.response.TicketOrderResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.service.excel.ExportExcelService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;
import vn.tphcm.ddd.infrastructure.config.kafka.KafkaTopicConfig;
import vn.tphcm.ddd.infrastructure.mq.KafkaEventProducer;
import vn.tphcm.ddd.infrastructure.mq.export.ExportMQMessage;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "EXPORT-EXCEL")
public class ExportExcelServiceImpl implements ExportExcelService {
    private final TicketOrderAppService ticketOrderAppService;
    private final RedisInfrastructureService redisInfrastructureService;
    private final KafkaEventProducer kafkaEventProducer;
    private final ImageStorageService imageStorageService;

    private static final int PAGE_SIZE = 1000;
    private static final Duration LINK_VALID_FOR = Duration.ofMinutes(15);

    // private static final String XLS_CONTENT_TYPE = "applcation/vnd.ms-excel";
    private static final String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=UTF-8";
    // private static final String CSV_CONTENT_TYPE = "text/csv";

    @Override
    public void exportData(HttpServletResponse response, String nTable) throws IOException {
        List<TicketOrderResponse> list = ticketOrderAppService.findAll(nTable);

        String fileNameExport = "data-" + System.currentTimeMillis() + ".xlsx";

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileNameExport);

        ExcelWriterBuilder excelWriterBuilder = EasyExcelFactory.write(response.getOutputStream(),
                TicketOrderResponse.class);
        excelWriterBuilder.registerWriteHandler(new WriteHandler() {
        }).excelType(ExcelTypeEnum.XLSX).sheet().doWrite(list);
    }

    @Override
    public void exportDataWithThread(HttpServletResponse response, String nTable) throws IOException {
        log.info("handleExportTask-> {}", Thread.currentThread().getName());
    }

    @Override
    public ExportJobResponse requestExport(String yearMonth) {
        if (yearMonth == null || !yearMonth.matches("\\d{6}")) {
            throw new InvalidInputException("nTable must look like 202611");
        }

        ExportJobResponse job = new ExportJobResponse(UUID.randomUUID().toString(), 0, null, null);
        save(job);

        try {
            kafkaEventProducer.sendAndAwaitAck(KafkaTopicConfig.EXPORT_TOPIC, job.getJobId(),
                    new ExportMQMessage(job.getJobId(), yearMonth));
        } catch (Exception e) {
            log.error("[EXPORT] could not queue job {}", job.getJobId(), e);
            job.setStatus(2);
            job.setError("Could not start the export, please try again");
            save(job);
        }
        return job;
    }

    @Override
    public ExportJobResponse getExportJob(String jobId) {
        return redisInfrastructureService.getObject(jobKey(jobId), ExportJobResponse.class);
    }

    @Override
    public void exportToStorage(String jobId, String yearMonth) {
        Path file = null;
        try {
            file = Files.createTempFile("orders-" + yearMonth + "-", ".xlsx");

            try (OutputStream out = Files.newOutputStream(file);
                    ExcelWriter writer = EasyExcelFactory.write(out, TicketOrderResponse.class)
                            .excelType(ExcelTypeEnum.XLSX).build()) {
                WriteSheet sheet = EasyExcelFactory.writerSheet("orders " + yearMonth).build();
                String cursor = null;
                PageResponse<TicketOrderResponse> page;
                do {
                    page = ticketOrderAppService.findPage(yearMonth, cursor, PAGE_SIZE);
                    writer.write(page.getContent(), sheet);
                    cursor = page.getNextCursor();
                } while (page.isHasMore());
            }
            String key = "exports/%s/orders-%s.xlsx".formatted(jobId, yearMonth);
            try (InputStream in = Files.newInputStream(file)) {
                imageStorageService.upload(key, in, Files.size(file), XLSX_CONTENT_TYPE);
            }

            save(new ExportJobResponse(jobId, 1, imageStorageService.presignedUrl(key, LINK_VALID_FOR), null));
        } catch (Exception e) {
            log.error("[EXPORT] job {} for {} failed", jobId, yearMonth, e);
            save(new ExportJobResponse(jobId, 2, null, "Export failed, please try again"));
        } finally {
            deleteQuietly(file);
        }

    }

    private void save(ExportJobResponse job) {
        redisInfrastructureService.setObject(jobKey(job.getJobId()), job);
    }

    private static String jobKey(String jobId) {
        return "EXPORT:JOB:" + jobId;
    }

    private static void deleteQuietly(Path file) {
        try {
            if (file != null) {
                Files.deleteIfExists(file);
            }
        } catch (IOException e) {
            log.warn("[EXPORT] temp file {} not deleted", file, e);
        }
    }

}
