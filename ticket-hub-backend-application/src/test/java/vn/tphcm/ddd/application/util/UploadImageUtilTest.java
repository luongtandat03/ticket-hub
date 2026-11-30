package vn.tphcm.ddd.application.util;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;
import vn.tphcm.ddd.infrastructure.storage.impl.ImageStorageServiceImpl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UploadImageUtilTest {
    private final ImageStorageService storage = mock(ImageStorageService.class);
    private final UploadImageUtil util = new UploadImageUtil(storage);
    private final InputStream image = new ByteArrayInputStream(new byte[]{1, 2, 3});

    @Test
    void validImage_isStoredUnderRandomNameInTicketsFolder() {
        // the bytes are read for resizing and re-sent as a new stream; 3 bytes cannot be decoded, so they go up as uploaded
        when(storage.upload(anyString(), any(InputStream.class), eq(3L), eq("image/png"))).thenReturn("https://cdn/x.png");

        assertEquals("https://cdn/x.png", util.uploadImage(image, 3, "image/png"));

        verify(storage).upload(matches("tickets/[0-9a-f-]{36}\\.png"), any(InputStream.class), eq(3L), eq("image/png"));
    }

    @Test
    void nonImageOrMissingContentType_isRejectedBeforeUpload() {
        assertThrows(InvalidInputException.class, () -> util.uploadImage(image, 3, "text/html"));
        assertThrows(InvalidInputException.class, () -> util.uploadImage(image, 3, null));

        verifyNoInteractions(storage);
    }

    @Test
    void emptyOrTooLargeImage_isRejectedBeforeUpload() {
        assertThrows(InvalidInputException.class, () -> util.uploadImage(image, 0, "image/jpeg"));
        assertThrows(InvalidInputException.class, () -> util.uploadImage(image, 5L * 1024 * 1024 + 1, "image/jpeg"));

        verifyNoInteractions(storage);
    }

    /** Goes through the real S3 adapter: createTicket hands over the saved URL, S3 must receive the object key. */
    @Test
    @SuppressWarnings("unchecked")
    void delete_removesTheObjectBehindTheImageUrl() {
        S3Client s3 = mock(S3Client.class);
        ImageStorageServiceImpl s3Storage = new ImageStorageServiceImpl(s3, mock(S3Presigner.class));
        ReflectionTestUtils.setField(s3Storage, "bucket", "tickethub-images");

        new UploadImageUtil(s3Storage).delete("https://tickethub-images.s3.ap-southeast-1.amazonaws.com/tickets/a.png");

        ArgumentCaptor<Consumer<DeleteObjectRequest.Builder>> request = ArgumentCaptor.forClass(Consumer.class);
        verify(s3).deleteObject(request.capture());
        DeleteObjectRequest.Builder built = DeleteObjectRequest.builder();
        request.getValue().accept(built);
        assertEquals("tickets/a.png", built.build().key());
    }
}
