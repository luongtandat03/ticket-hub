/*
 * @ (#) OrderStatsResponse.java       1.0     11/27/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/27/2026
 */

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class OrderStatsResponse {
    private String month;
    private BigDecimal revenue;
    private long ticketsSold;
    private long paidOrders;
    private long pendingOrders;
    private long cancelledOrders;
    private List<Day> days;
    private List<Concert> concerts;

    public record Day(LocalDate date, BigDecimal revenue, long tickets) {
    }

    public record Concert(String ticketId, String name, BigDecimal revenue, long tickets) {
        public Concert plus(Concert other) {
            return new Concert(ticketId, name, revenue.add(other.revenue), tickets + other.tickets);
        }
    }
}