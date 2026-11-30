package vn.tphcm.ddd.application.cronjob;

import org.junit.jupiter.api.Test;
import vn.tphcm.ddd.domain.service.TicketDomainService;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;
import vn.tphcm.ddd.infrastructure.storage.StoredImage;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrphanImageCleanUpJobTest {
    private static final String S3 = "https://tickethub-images.s3.ap-southeast-1.amazonaws.com/";
    private static final Instant OLD = Instant.now().minus(Duration.ofDays(3));
    private static final Instant JUST_NOW = Instant.now().minus(Duration.ofMinutes(5));

    private final ImageStorageService storage = mock(ImageStorageService.class);
    private final TicketDomainService domain = mock(TicketDomainService.class);

    private OrphanImageCleanUpJob job(JobLock lock) {
        return new OrphanImageCleanUpJob(storage, domain, lock);
    }

    @Test
    void deletesOnlyOldImagesThatNoTicketUses() {
        when(domain.findAllImageUrls()).thenReturn(List.of(S3 + "tickets/used.jpg"));
        when(storage.list("tickets/")).thenReturn(List.of(
                new StoredImage("tickets/used.jpg", OLD),
                new StoredImage("tickets/orphan.jpg", OLD),
                new StoredImage("tickets/uploading.jpg", JUST_NOW)));

        job(TestJobLocks.alwaysAcquired()).deleteOrphanImages();

        verify(storage).deleteKey("tickets/orphan.jpg");
        verify(storage, never()).deleteKey("tickets/used.jpg");
        verify(storage, never()).deleteKey("tickets/uploading.jpg");
    }

    @Test
    void imageServedFromAnotherHost_isStillRecognisedAsUsed() {
        when(domain.findAllImageUrls()).thenReturn(List.of("https://cdn.example.com/tickets/used.jpg"));
        when(storage.list("tickets/")).thenReturn(List.of(new StoredImage("tickets/used.jpg", OLD)));

        job(TestJobLocks.alwaysAcquired()).deleteOrphanImages();

        verify(storage, never()).deleteKey(anyString());
    }

    @Test
    void blankOrMissingUrlsInDatabase_doNotBreakTheJob() {
        when(domain.findAllImageUrls()).thenReturn(Arrays.asList("", null, "/images/landing/seed.jpg"));
        when(storage.list("tickets/")).thenReturn(List.of(new StoredImage("tickets/orphan.jpg", OLD)));

        job(TestJobLocks.alwaysAcquired()).deleteOrphanImages();

        verify(storage).deleteKey("tickets/orphan.jpg");
    }

    @Test
    void oneFailedDelete_doesNotStopTheRest() {
        when(domain.findAllImageUrls()).thenReturn(List.of());
        when(storage.list("tickets/")).thenReturn(List.of(
                new StoredImage("tickets/a.jpg", OLD),
                new StoredImage("tickets/b.jpg", OLD)));
        doThrow(new RuntimeException("S3 down")).when(storage).deleteKey("tickets/a.jpg");

        job(TestJobLocks.alwaysAcquired()).deleteOrphanImages();

        verify(storage).deleteKey("tickets/b.jpg");
    }

    @Test
    void databaseError_deletesNothing() {
        when(domain.findAllImageUrls()).thenThrow(new RuntimeException("DB down"));

        assertThrows(RuntimeException.class, () -> job(TestJobLocks.alwaysAcquired()).deleteOrphanImages());

        verify(storage, never()).deleteKey(anyString());
    }

    @Test
    void anotherInstanceHoldsTheLock_jobSkips() {
        job(TestJobLocks.heldByAnotherInstance()).deleteOrphanImages();

        verifyNoInteractions(storage, domain);
    }
}
