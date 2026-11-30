/*
 * @ (#) MyOrderResponse.java       1.0     11/22/2026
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
public class MyOrderResponse {
    private String orderNumber;
    private int status;
    private int quantity;
    private BigDecimal totalAmount;
    private LocalDateTime orderDate;
    private LocalDateTime expiresAt;
    private String ticketId;
    private String eventName;
    private String artist;
    private String city;
    private String imageUrl;
    private LocalDateTime eventStart;
    private String ticketClass;
    private String seats;
}
