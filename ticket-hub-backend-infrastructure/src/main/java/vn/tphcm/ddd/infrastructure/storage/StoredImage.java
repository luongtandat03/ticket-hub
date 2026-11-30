/*
 * @ (#) StoredImage.java       1.0     11/18/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */
package vn.tphcm.ddd.infrastructure.storage;

/*
 * @author: Luong Tan Dat
 * @date: 11/18/2026
 */

import java.time.Instant;

public record StoredImage(String key, Instant lastModified) {
}
