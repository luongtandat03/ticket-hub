/*
 * @ (#) DiscountResponse.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class DiscountResponse {
    private String code;
    private int percentOff;
    private BigDecimal discount;
    private BigDecimal total;
}
