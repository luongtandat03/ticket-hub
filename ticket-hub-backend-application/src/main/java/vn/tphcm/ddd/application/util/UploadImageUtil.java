/*
 * @ (#) UploadImageUtil.java       1.0     11/18/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.util;
/*
 * @author: Luong Tan Dat
 * @date: 11/18/2026
 */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UploadImageUtil {
    private final ImageStorageService imageStorageService;

    private static final Map<String, String> IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    static final int MAX_WIDTH = 1920;

    public String uploadImage(InputStream content, long size, String contentType) {
        String extension = contentType == null ? null : IMAGE_EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new InvalidInputException("Only JPEG, PNG or WebP images are allowed");
        }
        if (size <= 0 || size > MAX_IMAGE_BYTES) {
            throw new InvalidInputException("Image must be smaller than 5 MB");
        }

        byte[] original;
        try {
            original = content.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded image", e);
        }

        byte[] resized = resize(original);
        if (resized != null && resized.length < original.length) {
            String key = "tickets/%s.jpg".formatted(UUID.randomUUID());
            return imageStorageService.upload(key, new ByteArrayInputStream(resized), resized.length, "image/jpeg");
        }

        String key = "tickets/%s.%s".formatted(UUID.randomUUID(), extension);
        return imageStorageService.upload(key, new ByteArrayInputStream(original), original.length, contentType);

    }

    private static byte[] resize(byte[] image) {
        try {
            return ImageResizer.toJpeg(image, MAX_WIDTH);
        } catch (IOException | RuntimeException e) {
            log.warn("Image not resized, storing it as uploaded", e);
            return null;
        }
    }

    public void delete(String key) {
        imageStorageService.deleteKey(ImageStorageService.keyOf(key));
    }
}
