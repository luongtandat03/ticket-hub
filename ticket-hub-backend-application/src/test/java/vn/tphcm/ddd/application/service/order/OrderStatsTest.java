/*
 * @ (#) OrderStatsTest.java       1.0     11/27/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.order;
/*
 * @author: Luong Tan Dat
 * @date: 11/27/2026
 */

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.tphcm.ddd.application.dto.response.OrderStatsResponse;
import vn.tphcm.ddd.application.dto.response.TicketDetailResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.service.order.impl.TicketOrderAppServiceImpl;
import vn.tphcm.ddd.application.service.ticket.TicketDetailAppService;
import vn.tphcm.ddd.domain.model.Ticket;
import vn.tphcm.ddd.domain.service.OrderDeductionDomainService;
import vn.tphcm.ddd.domain.service.TicketDomainService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderStatsTest {
    @Mock OrderDeductionDomainService orderDeductionDomainService;
    @Mock TicketDetailAppService ticketDetailAppService;
    @Mock TicketDomainService ticketDomainService;

    @InjectMocks TicketOrderAppServiceImpl service;

    /** A GROUP BY row the way MySQL returns it: DAY() and status as Integer, COUNT as Long, SUMs as BigDecimal. */
    private static Object[] row(int day, int status, String ticketClass, long orders, long tickets, String amount) {
        return new Object[]{day, status, ticketClass, orders, BigDecimal.valueOf(tickets), new BigDecimal(amount)};
    }

    private static TicketDetailResponse ticketClass(String concertId) {
        return TicketDetailResponse.builder().activityId(concertId).build();
    }

    private static Ticket concert(String name) {
        Ticket ticket = new Ticket();
        ticket.setName(name);
        return ticket;
    }

    @Test
    void sumsPaidOrdersByDayAndConcert() {
        when(orderDeductionDomainService.findDailyStats("202611")).thenReturn(List.of(
                row(3, 1, "vip-a", 2, 3, "3000000.00"),
                row(3, 1, "std-a", 1, 2, "800000.00"),
                row(3, 0, "vip-a", 4, 4, "4000000.00"),
                row(15, 1, "vip-b", 1, 1, "2000000.00"),
                row(15, 2, "std-a", 3, 6, "2400000.00"),
                row(31, 1, "vip-b", 1, 1, "9.00"))); // DAY() outside November: ignored, never an exception
        when(ticketDetailAppService.getTicketDetail("vip-a", null)).thenReturn(ticketClass("concert-a"));
        when(ticketDetailAppService.getTicketDetail("std-a", null)).thenReturn(ticketClass("concert-a"));
        when(ticketDetailAppService.getTicketDetail("vip-b", null)).thenReturn(ticketClass("concert-b"));
        when(ticketDomainService.getTicketById("concert-a")).thenReturn(concert("Den Vau Live"));
        when(ticketDomainService.getTicketById("concert-b")).thenReturn(null);

        OrderStatsResponse stats = service.monthStats("202611");

        assertEquals(0, new BigDecimal("5800000").compareTo(stats.getRevenue()));
        assertEquals(6, stats.getTicketsSold());
        assertEquals(5, stats.getPaidOrders()); // the day-31 row still counts as an order, only its money is dropped
        assertEquals(4, stats.getPendingOrders());
        assertEquals(3, stats.getCancelledOrders());

        assertEquals(30, stats.getDays().size());
        OrderStatsResponse.Day third = stats.getDays().get(2);
        assertEquals(LocalDate.of(2026, 11, 3), third.date());
        assertEquals(0, new BigDecimal("3800000").compareTo(third.revenue()));
        assertEquals(5, third.tickets());
        assertEquals(0, BigDecimal.ZERO.compareTo(stats.getDays().get(0).revenue()));

        // two ticket classes of concert A add up and beat concert B; a deleted concert keeps a readable name
        assertEquals(List.of("concert-a", "concert-b"), stats.getConcerts().stream().map(OrderStatsResponse.Concert::ticketId).toList());
        assertEquals("Den Vau Live", stats.getConcerts().get(0).name());
        assertEquals(0, new BigDecimal("3800000").compareTo(stats.getConcerts().get(0).revenue()));
        assertEquals(5, stats.getConcerts().get(0).tickets());
        assertEquals("Unknown concert", stats.getConcerts().get(1).name());
    }

    @Test
    void emptyMonthHasZeroDaysAndNoConcerts() {
        when(orderDeductionDomainService.findDailyStats("202602")).thenReturn(List.of());

        OrderStatsResponse stats = service.monthStats("202602");

        assertEquals(28, stats.getDays().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(stats.getRevenue()));
        assertTrue(stats.getConcerts().isEmpty());
        verifyNoInteractions(ticketDomainService);
    }

    @Test
    void rejectsABadMonthBeforeTouchingTheDatabase() {
        assertThrows(InvalidInputException.class, () -> service.monthStats("2026-11"));
        assertThrows(InvalidInputException.class, () -> service.monthStats(null));
        verifyNoInteractions(orderDeductionDomainService);
    }
}
