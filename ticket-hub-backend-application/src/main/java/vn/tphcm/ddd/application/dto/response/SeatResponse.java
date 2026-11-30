/*
 * @ (#) SeatRepository.java       1.0     11/20/2026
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

@Getter
@Builder
public class SeatResponse {
    private String id;
    private String section;
    private String row;
    private int number;
    private String ticketItemId;
    private String ticketClass;
    private BigDecimal price;
    private String state;
}
