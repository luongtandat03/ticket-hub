/*
 * @ (#) CacheEvictMQMessage.java       1.0     11/25/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.mq.cache;
/*
 * @author: Luong Tan Dat
 * @date: 11/25/2026
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CacheEvictMQMessage {
    private String cache;
    private String key;
}
