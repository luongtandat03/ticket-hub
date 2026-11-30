/*
 * @ (#) SingerResponse.java       1.0     11/22/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/22/2026
 */

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class SingerResponse {
    private String name;
    private String imageUrl;
    private String ticketId;
    private String city;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal minPrice;
}
