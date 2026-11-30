/*
 * @ (#) ImageStorageServiceImpl.java       1.0     11/16/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.storage.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/16/2026
 */

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import vn.tphcm.ddd.infrastructure.storage.ImageStorageService;
import vn.tphcm.ddd.infrastructure.storage.StoredImage;

import java.io.InputStream;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Image-Storage")
public class ImageStorageServiceImpl implements ImageStorageService {
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    @Value("${aws.s3.bucket}")
    private String bucket;

    @Override
    public String upload(String key, InputStream inputStream, long size, String contentType) {

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build();
        s3Client.putObject(request, RequestBody.fromInputStream(inputStream, size));

        return s3Client.utilities().getUrl(url -> url.bucket(bucket).key(key)).toString();
    }

    @Override
    public void deleteKey(String key) {
        s3Client.deleteObject(request -> request.bucket(bucket).key(key));
    }

    @Override
    public List<StoredImage> list(String prefix) {
        return s3Client.listObjectsV2Paginator(request -> request.bucket(bucket).prefix(prefix))
                .contents().stream()
                .map(object -> new StoredImage(object.key(), object.lastModified()))
                .toList();
    }

    @Override
    public String presignedUrl(String key, Duration validFor) {
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
                .signatureDuration(validFor)
                .getObjectRequest(get -> get.bucket(bucket).key(key))
                .build();
        return s3Presigner.presignGetObject(request).url().toString();
    }
}
