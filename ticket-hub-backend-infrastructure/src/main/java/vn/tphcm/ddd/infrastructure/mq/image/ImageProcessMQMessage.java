/*
 * @ (#) image.java       1.0     11/24/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.mq.image;
/*
 * @author: Luong Tan Dat
 * @date: 11/24/2026
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageProcessMQMessage {
    private String ownerType;
    private String ownerId;
    private String imageUrl;
    private long timestamp;
}
