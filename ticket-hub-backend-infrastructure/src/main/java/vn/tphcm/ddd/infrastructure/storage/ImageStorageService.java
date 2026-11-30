/*
 * @ (#) ImageStorageService.java       1.0     11/16/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.storage;
/*
 * @author: Luong Tan Dat
 * @date: 11/16/2026
 */

import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.util.List;

public interface ImageStorageService {
    String upload(String key, InputStream inputStream, long size, String contentType);

    void deleteKey(String key);

    List<StoredImage> list(String prefix);

    String presignedUrl(String key, Duration validFor);

    static String keyOf(String url) {
        return URI.create(url).getPath().substring(1);
    }
}
