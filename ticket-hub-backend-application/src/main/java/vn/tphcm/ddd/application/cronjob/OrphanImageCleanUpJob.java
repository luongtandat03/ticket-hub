/*
 * @ (#) OrphanImageCleanUp.java       1.0     11/18/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.cronjob;
/*
 * @author: Luong Tan Dat
 * @date: 11/18/2026
 */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.domain.service.TicketDomainService;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;
import vn.tphcm.ddd.infrastructure.storage.StoredImage;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ORPHAN-IMAGE-CLEAN-UP")
public class OrphanImageCleanUpJob {
    private static final String PREFIX = "tickets/";

    private static final Duration MIN_AGE = Duration.ofDays(1);

    private final ImageStorageService imageStorageService;
    private final TicketDomainService ticketDomainService;
    private final JobLock jobLock;

    @Scheduled(cron = "0 0 3 * * *") // 03:00 every day, when traffic is lowest
    public void deleteOrphanImages() {
        jobLock.runExclusively("ORPHAN-IMAGE-CLEANUP", this::deleteOrphanImagesNow);
    }

    void deleteOrphanImagesNow() {
        Set<String> usedKeys = ticketDomainService.findAllImageUrls().stream()
                .filter(url -> url != null && !url.isBlank())
                .map(ImageStorageService::keyOf)
                .collect(Collectors.toSet());
        Instant uploadedBefore = Instant.now().minus(MIN_AGE);

        for (StoredImage image : imageStorageService.list(PREFIX)) {
            if (usedKeys.contains(image.key()) || image.lastModified().isAfter(uploadedBefore)) {
                continue;
            }
            try {
                imageStorageService.deleteKey(image.key());
                log.info("Deleted orphan image {}", image.key());
            } catch (Exception e) {
                log.error("Could not delete orphan image {}", image.key(), e);
            }
        }
    }
}
