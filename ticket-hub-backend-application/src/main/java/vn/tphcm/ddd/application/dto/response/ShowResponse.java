/*
 * @ (#) ShowRepository.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class ShowResponse {
    private String id;
    private LocalDateTime startTime;
    private long available;
    private BigDecimal minPrice;
}
