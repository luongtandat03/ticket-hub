package vn.tphcm.ddd.infrastructure.storage;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.paginators.ListObjectsV2Iterable;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import vn.tphcm.ddd.infrastructure.storage.impl.ImageStorageServiceImpl;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ImageStorageServiceImplTest {
    private final S3Client s3 = mock(S3Client.class);
    private final S3Presigner s3Presigner = mock(S3Presigner.class);
    private final ImageStorageServiceImpl storage = new ImageStorageServiceImpl(s3, s3Presigner);

    {
        ReflectionTestUtils.setField(storage, "bucket", "tickethub-images");
    }

    @Test
    void upload_putsObjectWithContentType_andReturnsPublicUrl() {
        when(s3.utilities()).thenReturn(S3Utilities.builder().region(Region.AP_SOUTHEAST_1).build());

        String url = storage.upload("tickets/a.png", new ByteArrayInputStream(new byte[] { 1, 2, 3 }), 3, "image/png");

        ArgumentCaptor<PutObjectRequest> request = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3).putObject(request.capture(), any(RequestBody.class));
        assertEquals("tickethub-images", request.getValue().bucket());
        assertEquals("tickets/a.png", request.getValue().key());
        assertEquals("image/png", request.getValue().contentType());
        assertEquals("https://tickethub-images.s3.ap-southeast-1.amazonaws.com/tickets/a.png", url);
    }

    @Test
    void keyOf_readsThePathOfS3AndCdnUrls() {
        assertEquals("tickets/a.png",
                ImageStorageService.keyOf("https://tickethub-images.s3.ap-southeast-1.amazonaws.com/tickets/a.png"));
        assertEquals("tickets/a.png", ImageStorageService.keyOf("https://cdn.example.com/tickets/a.png"));
    }

    @Test
    void deleteKey_removesExactlyThatKey() {
        storage.deleteKey("tickets/a.png");

        DeleteObjectRequest request = capturedDelete();
        assertEquals("tickethub-images", request.bucket());
        assertEquals("tickets/a.png", request.key());
    }

    @Test
    @SuppressWarnings("unchecked")
    void list_followsEveryPageOfThePrefix() {
        when(s3.listObjectsV2Paginator(any(Consumer.class))).thenAnswer(call -> {
            ListObjectsV2Request.Builder first = ListObjectsV2Request.builder();
            ((Consumer<ListObjectsV2Request.Builder>) call.getArgument(0)).accept(first);
            assertEquals("tickethub-images", first.build().bucket());
            assertEquals("tickets/", first.build().prefix());
            return new ListObjectsV2Iterable(s3, first.build());
        });
        Instant uploaded = Instant.parse("2026-11-01T00:00:00Z");
        when(s3.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(
                ListObjectsV2Response.builder().isTruncated(true).nextContinuationToken("page-2")
                        .contents(S3Object.builder().key("tickets/a.png").lastModified(uploaded).build()).build(),
                ListObjectsV2Response.builder().isTruncated(false)
                        .contents(S3Object.builder().key("tickets/b.png").lastModified(uploaded).build()).build());

        assertEquals(List.of(new StoredImage("tickets/a.png", uploaded), new StoredImage("tickets/b.png", uploaded)),
                storage.list("tickets/"));
    }

    @SuppressWarnings("unchecked")
    private DeleteObjectRequest capturedDelete() {
        ArgumentCaptor<Consumer<DeleteObjectRequest.Builder>> request = ArgumentCaptor.forClass(Consumer.class);
        verify(s3).deleteObject(request.capture());
        DeleteObjectRequest.Builder built = DeleteObjectRequest.builder();
        request.getValue().accept(built);
        return built.build();
    }
}
