/*
 * @ (#) TicketOrderAppServiceImpl.java       1.0     9/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.order.impl;
/*
 * @author: Luong Tan Dat
 * @date: 9/3/2026
 */

import jakarta.persistence.LockTimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.PessimisticLockException;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.*;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.schedule.OrderCancelSchedule;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.order.cache.StockOrderCacheService;
import vn.tphcm.ddd.application.service.ticket.TicketDetailAppService;
import vn.tphcm.ddd.domain.model.PaymentTransaction;
import vn.tphcm.ddd.domain.model.Ticket;
import vn.tphcm.ddd.domain.model.TicketOrder;
import vn.tphcm.ddd.domain.model.User;
import vn.tphcm.ddd.domain.service.OrderDeductionDomainService;
import vn.tphcm.ddd.domain.service.PaymentTransactionDomainService;
import vn.tphcm.ddd.domain.service.ShowSeatDomainService;
import vn.tphcm.ddd.domain.service.TicketDomainService;
import vn.tphcm.ddd.domain.service.TicketOrderDomainService;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedLocker;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RedisDistributedService;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j(topic = "TICKET-ORDER-APP-SERVICE")
@RequiredArgsConstructor
public class TicketOrderAppServiceImpl implements TicketOrderAppService {
    private final StockOrderCacheService stockOrderCacheService;
    private final TicketOrderDomainService ticketOrderDomainService;
    private final TicketDomainService ticketDomainService;
    private final OrderDeductionDomainService orderDeductionDomainService;
    private final OrderCancelSchedule orderCancelScheduleService;
    private final PaymentTransactionDomainService paymentTransactionDomainService;
    private final TransactionTemplate transactionTemplate;
    private final RedisDistributedService redisDistributedService;
    private final TokenAppService tokenAppService;
    private final ShowSeatDomainService showSeatDomainService;
    private final TicketDetailAppService ticketDetailAppService;

    private static final String TERMINAL = "OKS-SGN";

    private static final String FAILED_STOCK_TICKET = "TICKET_NOT_FOUND";
    private static final String OUT_STOCK_TICKET = "OUT_OF_STOCK";
    private static final String STOCK_CONFLICT = "STOCK_CONFLICT";
    private static final String PRICE_NOT_FOUND = "PRICE_NOT_FOUND";
    private static final String ERROR = "SERVER_ERROR";
    private static final long PAYMENT_GATEWAY_TIMEOUT_MINUTES = 15;
    private static final int MONTHS = 12;
    private static final DateTimeFormatter YEAR_MONTH = DateTimeFormatter.ofPattern("yyyyMM");
    private static final int TOP_CONCERTS = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStockCAS(String ticketId, int quantity) {
        if (quantity < 1) {
            return false;
        }

        try {
            int oldStockAvailable = stockOrderCacheService.decreaseStockCacheByLUA(ticketId, quantity);

            if (oldStockAvailable == 0) {
                log.info("Case: oldStockAvailable is 0");
                return false;
            }
            log.info("oldStockAvailable is {}", oldStockAvailable);

            boolean isDecreaseStockSuccess = ticketOrderDomainService.decreaseStockCAS(ticketId, oldStockAvailable,
                    quantity);

            if (isDecreaseStockSuccess) {
                LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());

                TicketOrder ticketOrder = createTicketOrder(ticketId, quantity, now);

                String nTable = LocalDateTime.now(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyyMM"));
                orderDeductionDomainService.insertOrder(nTable, ticketOrder);
            }

            return true;
        } catch (PessimisticLockException e) {
            log.warn("Pessimistic Locking failed for ticketId={}", ticketId, e);
            return false;
        } catch (LockTimeoutException e) {
            log.error("Lock timeout while processing ticketId={}", ticketId, e);
            return false;
        } catch (Exception e) {
            log.error("Unexpected error when decreasing stock for ticketId={}", ticketId, e);
            return false;
        }
    }

    private static @NonNull TicketOrder createTicketOrder(String ticketId, int quantity, LocalDateTime now) {
        TicketOrder ticketOrder = new TicketOrder();

        ticketOrder.setTicketId(ticketId);
        ticketOrder.setQuantity(quantity);
        ticketOrder.setOrderStatus(1);
        ticketOrder.setTotalAmount(new BigDecimal(quantity * 5000));
        ticketOrder.setTerminalId(TERMINAL);
        ticketOrder.setOrderDate(now);
        ticketOrder.setOrderNotes("Order -> Pending");
        ticketOrder.setCreatedAt(now);
        ticketOrder.setUpdatedAt(now);
        return ticketOrder;
    }

    @Override
    public List<TicketOrderResponse> findAll(String yearMonth) {
        List<Object[]> results = orderDeductionDomainService.findAll(yearMonth);

        if (results != null) {
            return getTicketOrderResponses(results);
        }
        return Collections.emptyList();
    }

    @Override
    public TicketOrderResponse findByOrderNumber(String orderNumber) {
        String yearMonth = extractYearMonthFromOrderNumber(orderNumber);
        Object[] result = orderDeductionDomainService.findByOrderNumber(yearMonth, orderNumber);

        return result != null ? toResponse(result) : null;
    }

    @Override
    public List<TicketOrderResponse> findByDateRange(String nTable, LocalDateTime startDate, LocalDateTime endDate) {
        List<Object[]> results = orderDeductionDomainService.findByDateRange(nTable, startDate, endDate);
        if (results != null) {
            return getTicketOrderResponses(results);
        }

        return Collections.emptyList();
    }

    @Override
    @Transactional
    public boolean cancelOrder(String orderNumber) {
        log.info("Cancel order with orderNumber: {}", orderNumber);

        String keyLock = genEventCancelKeyLock(orderNumber);
        RedisDistributedLocker locker = redisDistributedService.getRedisDistributedLock(keyLock);

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        try {
            boolean isLocker = locker.tryLock(1, 5, TimeUnit.SECONDS);

            if (!isLocker) {
                log.warn("System is processing this order, please wait... {}", orderNumber);
                return false;
            }

            TicketOrderResponse response = findByOrderNumber(orderNumber);

            return handleTicketOrder(response, user.getId());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException("Order was interrupted, please try again later " + e.getMessage());
        } finally {
            locker.unlock();
        }
    }

    @Override
    public boolean cancelOrderAfterPayment(String orderNumber) {
        log.info("Cancel order after payment with orderNumber: {}", orderNumber);

        String keyLock = "LOCK:CANCEL:" + orderNumber;
        RedisDistributedLocker locker = redisDistributedService.getRedisDistributedLock(keyLock);

        try {
            boolean isLocker = locker.tryLock(1, 5, TimeUnit.SECONDS);

            if (!isLocker) {
                log.warn("System is processing this order , please wait... {}", orderNumber);
                return false;
            }

            TicketOrderResponse response = findByOrderNumber(orderNumber);

            if (response == null) {
                return false;
            }

            return handleCancelOrderWithoutUserId(response);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException("Order was interrupted, please try again later " + e.getMessage());
        } finally {
            locker.unlock();
        }
    }

    private boolean handleCancelOrderWithoutUserId(TicketOrderResponse response) {
        if (response.getOrderStatus() == 2) {
            log.info("Order has been cancelled");
            return true;
        }

        String yearMonth = extractYearMonthFromOrderNumber(response.getOrderNumber());
        boolean isUpdated = orderDeductionDomainService.compareAndSetOrderStatus(yearMonth, response.getOrderNumber(),
                0, 2);

        if (!isUpdated) {
            log.error("Failed to update order status: {}", response.getOrderNumber());
            return false;
        }

        restoreStockTicketOrder(response.getTicketId(), response.getQuantity());

        showSeatDomainService.releaseOrder(response.getOrderNumber());

        log.info("Cancel Order Successfully: {}", response.getOrderNumber());

        return true;
    }

    @Override
    public PageResponse<TicketOrderResponse> findPage(String yearMonth, String lastId, int limit) {
        List<Object[]> results = orderDeductionDomainService.findPage(yearMonth, lastId, limit);

        List<TicketOrderResponse> items = getTicketOrderResponses(results);

        boolean hasMore = results.size() == limit;

        String nextCursor = hasMore ? String.valueOf(results.getLast()[0]) : null;

        return new PageResponse<>(items, nextCursor, hasMore);
    }

    @Override
    // @Transactional(rollbackFor = Exception.class)
    public PlaceOrderResponse placeOrderCAS(String ticketId, int quantity) {
        // boolean isRedisDecremented = false;

        int redisResult = stockOrderCacheService.decreaseStockCache(ticketId, quantity);

        if (redisResult == -1) {
            log.info("placeOrderCAS: cache miss for ticketId = {}, warning up ...", ticketId);
            boolean warned = stockOrderCacheService.addStockAvailableToCache(ticketId);
            if (!warned) {
                return PlaceOrderResponse.fail(FAILED_STOCK_TICKET, "Not found event");
            }
            redisResult = stockOrderCacheService.decreaseStockCache(ticketId, quantity);
        }

        if (redisResult == 0) {
            log.info("placeOrderCAS: cache miss for ticketId = {}", ticketId);
            return PlaceOrderResponse.fail(OUT_STOCK_TICKET, "Out stock, please try again later");
        }

        String orderNumber;
        String nTable;

        try {
            // isRedisDecremented = true;

            // boolean isDecreaseStockSuccess =
            // ticketOrderDomainService.decreaseStock(ticketId, quantity);
            // if (!isDecreaseStockSuccess) {
            // stockOrderCacheService.increaseStockCacheByLUA(ticketId, quantity);
            // log.warn("placeOrderCAS: price not found for ticketId = {}, rollback redis",
            // ticketId);
            // return PlaceOrderResponse.fail(STOCK_CONFLICT, "Booking unsuccessful, please
            // try again later");
            // }

            long unitPrice = stockOrderCacheService.getEffectivePrice(ticketId);

            if (unitPrice <= 0) {
                stockOrderCacheService.increaseStockCacheByLUA(ticketId, quantity);
                log.warn("placeOrderCAS: price not found  for ticketId = {}, rollback redis", ticketId);
                return PlaceOrderResponse.fail(PRICE_NOT_FOUND, "Do not confirm price");
            }

            User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            orderNumber = genOrderNumber(user.getId());
            nTable = extractYearMonthFromOrderNumber(orderNumber);

            TicketOrder order = TicketOrder.builder()
                    .ticketId(ticketId)
                    .quantity(quantity)
                    .orderStatus(0)
                    .userId(user.getId())
                    .orderNumber(orderNumber)
                    .totalAmount(new BigDecimal(unitPrice * quantity))
                    .terminalId(TERMINAL)
                    .orderNotes("Order -> Pending")
                    .build();

            boolean placed = Boolean.TRUE.equals(transactionTemplate.execute(status -> {

                orderDeductionDomainService.insertOrder(nTable, order);

                log.info("placeOrderCAS: success | ticketId={} orderNumber={}", ticketId, orderNumber);

                if (!ticketOrderDomainService.decreaseStock(ticketId, quantity)) {
                    status.setRollbackOnly();
                    return false;
                }

                return true;
            }));

            if (!placed) {
                stockOrderCacheService.increaseStockCacheByLUA(ticketId, quantity);
                return PlaceOrderResponse.fail(STOCK_CONFLICT, "Booking unsuccessful, please try again later");
            }
        } catch (Exception e) {
            log.error("placeOrderCAS: error for ticketId={}", ticketId, e);
            stockOrderCacheService.increaseStockCacheByLUA(ticketId, quantity);

            return PlaceOrderResponse.fail(ERROR, "Server error, please try again later");
        }

        try {
            orderCancelScheduleService.scheduleTimeout(orderNumber, nTable, ticketId, quantity);
        } catch (Exception e) {
            log.error("placeOrderCAS: scheduleTimeout failed, safety-net job will cancel {}", orderNumber, e);
        }

        log.info("placeOrderCAS: success | ticketId={} orderNumber={}", ticketId, orderNumber);
        return PlaceOrderResponse.success(orderNumber);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelExpiredOrder(String orderNumber) {
        RedisDistributedLocker locker = redisDistributedService.getRedisDistributedLock("LOCK:PAYMENT:" + orderNumber);

        try {
            boolean isLock = locker.tryLock(1, 5, TimeUnit.SECONDS);

            if (!isLock) {
                return false;
            }

            TicketOrderResponse response = findByOrderNumber(orderNumber);

            if (response == null || response.getOrderStatus() != 0) {
                log.info("[ORDER-TIMEOUT] order {} is not pending anymore, skip!", orderNumber);
                return false;
            }

            PaymentTransaction paymentTransaction = paymentTransactionDomainService.findByOrderNumber(orderNumber);

            if (paymentTransaction != null && Integer.valueOf(1).equals(paymentTransaction.getPaymentStatus())) {
                orderCancelScheduleService.scheduleAt(new OrderCancelSchedule.TimeoutPayload(
                        orderNumber,
                        extractYearMonthFromOrderNumber(orderNumber),
                        response.getTicketId(),
                        response.getQuantity()),
                        System.currentTimeMillis() + 5 * 60_000L);
                log.info("[ORDER-TIMEOUT] order {} has an unresolved payment, postpone cancel", orderNumber);
                return false;
            }

            // if (isPaymentStillOpen(paymentTransaction)) {
            // long retryAt =
            // paymentTransaction.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            // + (PAYMENT_GATEWAY_TIMEOUT_MINUTES + 1) * 60000L;
            //
            // orderCancelScheduleService.scheduleAt(
            // new OrderCancelSchedule.TimeoutPayload(orderNumber,
            // extractYearMonthFromOrderNumber(orderNumber),
            // response.getTicketId(),
            // response.getQuantity()), retryAt
            // );
            //
            // log.info("[ORDER-TIMEOUT] order {} has an open payment, postpone cancel",
            // orderNumber);
            //
            // return false;
            // }

            boolean isCancelled = handleCancelOrderWithoutUserId(response);

            log.info("[ORDER-TIMEOUT] order {} cancelled={}", orderNumber, isCancelled);

            return isCancelled;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[ORDER-TIMEOUT] order {} has been interrupted", orderNumber, e);
            return false;
        } finally {
            locker.unlock();
        }
    }

    @Override
    public boolean markOrderPaid(String orderNumber) {
        boolean paid = orderDeductionDomainService.compareAndSetOrderStatus(
                extractYearMonthFromOrderNumber(orderNumber),
                orderNumber, 0, 1);
        if (paid) {
            showSeatDomainService.markSold(orderNumber);
        }
        return paid;
    }

    @Override
    public List<TicketOrderResponse> findTicketByCustomer(String jwt, String yearMonth) {
        String userId = tokenAppService.validateAndGetUserId(jwt, 1);

        List<Object[]> results = orderDeductionDomainService.findTicketByCustomer(yearMonth, userId);

        if (results == null || results.isEmpty()) {
            return Collections.emptyList();
        }
        return getTicketOrderResponses(results);
    }

    @Override
    public String seatLabels(String orderNumber) {
        return showSeatDomainService.findByOrderNumber(orderNumber).stream()
                .map(seat -> seat.getSection() + " " + seat.getRowLabel() + seat.getSeatNumber())
                .collect(Collectors.joining());
    }

    @Override
    public List<MyOrderResponse> findMyOrders(String jwt) {
        YearMonth month = YearMonth.now();
        List<TicketOrderResponse> orders = new ArrayList<>();
        for (int i = 0; i < MONTHS; i++) {
            orders.addAll(findTicketByCustomer(jwt, month.minusMonths(i).format(YEAR_MONTH)));
        }

        return orders.stream()
                .sorted(Comparator.comparing(TicketOrderResponse::getCreatedAt).reversed())
                .map(this::toMyOrder)
                .toList();
    }

    @Override
    public OrderStatsResponse monthStats(String yearMonth) {
        YearMonth month;
        try {
            month = YearMonth.parse(yearMonth, YEAR_MONTH);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidInputException("Invalid month, expected yyyyMM");
        }

        BigDecimal[] dayRevenue = new BigDecimal[month.lengthOfMonth()];
        long[] dayTickets = new long[month.lengthOfMonth()];
        Arrays.fill(dayRevenue, BigDecimal.ZERO);
        long[] ordersByStatus = new long[3];
        Map<String, OrderStatsResponse.Concert> byTicketClass = new HashMap<>();

        for (Object[] row : orderDeductionDomainService.findDailyStats(yearMonth)) {
            int day = ((Number) row[0]).intValue();
            int status = ((Number) row[1]).intValue();
            long tickets = ((Number) row[4]).longValue();
            BigDecimal amount = row[5] == null ? BigDecimal.ZERO : new BigDecimal(row[5].toString());

            if (status >= 0 && status < ordersByStatus.length) {
                ordersByStatus[status] += ((Number) row[3]).longValue();
            }
            if (status != 1 || day < 1 || day > dayRevenue.length) {
                continue;
            }

            dayRevenue[day - 1] = dayRevenue[day - 1].add(amount);
            dayTickets[day - 1] += tickets;
            byTicketClass.merge((String) row[2], new OrderStatsResponse.Concert((String) row[2], null, amount, tickets),
                    OrderStatsResponse.Concert::plus);
        }

        List<OrderStatsResponse.Day> days = new ArrayList<>();
        for (int i = 0; i < dayRevenue.length; i++) {
            days.add(new OrderStatsResponse.Day(month.atDay(i + 1), dayRevenue[i], dayTickets[i]));
        }

        return OrderStatsResponse.builder()
                .month(yearMonth)
                .revenue(Arrays.stream(dayRevenue).reduce(BigDecimal.ZERO, BigDecimal::add))
                .ticketsSold(Arrays.stream(dayTickets).sum())
                .paidOrders(ordersByStatus[1])
                .pendingOrders(ordersByStatus[0])
                .cancelledOrders(ordersByStatus[2])
                .days(days)
                .concerts(topConcerts(byTicketClass.values()))
                .build();
    }

    private List<OrderStatsResponse.Concert> topConcerts(Collection<OrderStatsResponse.Concert> ticketClasses) {
        Map<String, OrderStatsResponse.Concert> byConcert = new HashMap<>();
        for (OrderStatsResponse.Concert sales : ticketClasses) {
            TicketDetailResponse ticketClass = ticketDetailAppService.getTicketDetail(sales.ticketId(), null);
            String concertId = ticketClass == null ? sales.ticketId() : ticketClass.getActivityId();
            byConcert.merge(concertId,
                    new OrderStatsResponse.Concert(concertId, null, sales.revenue(), sales.tickets()),
                    OrderStatsResponse.Concert::plus);
        }

        return byConcert.values().stream()
                .sorted(Comparator.comparing(OrderStatsResponse.Concert::revenue).reversed())
                .limit(TOP_CONCERTS)
                .map(concert -> {
                    Ticket event = ticketDomainService.getTicketById(concert.ticketId());
                    return new OrderStatsResponse.Concert(concert.ticketId(),
                            event == null ? "Unknown concert" : event.getName(), concert.revenue(), concert.tickets());
                })
                .toList();
    }

    private String genOrderNumber(String userId) {
        return TERMINAL + "-" + System.currentTimeMillis() + "-" + userId.replace("-", "");
    }

    private String extractYearMonthFromOrderNumber(String orderNumber) {
        try {
            String[] parts = orderNumber.split("-");
            if (parts.length < 2) {
                throw new IllegalArgumentException("Order number is invalid");
            }

            long timestamp = Long.parseLong(parts[2]);

            LocalDateTime time = Instant.ofEpochMilli(timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            return time.format(DateTimeFormatter.ofPattern("yyyyMM"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract year month from order number: " + orderNumber, e);
        }
    }

    private TicketOrderResponse toResponse(Object[] row) {
        return new TicketOrderResponse(
                (String) row[0],
                (String) row[1],
                (String) row[2],
                (String) row[3],
                (int) row[4],
                (int) row[5],
                (BigDecimal) row[6],
                (String) row[7],
                ((Timestamp) row[8]).toLocalDateTime(),
                (String) row[9],
                ((Timestamp) row[11]).toLocalDateTime(),
                ((Timestamp) row[10]).toLocalDateTime());
    }

    private List<TicketOrderResponse> getTicketOrderResponses(List<Object[]> results) {
        return results.stream().map(this::toResponse).toList();
    }

    private boolean handleTicketOrder(TicketOrderResponse ticketOrderResponse, String userId) {
        if (ticketOrderResponse == null || !ticketOrderResponse.getUserId().equals(userId)) {
            log.info("Order not found or not belong to user: {}", userId);
            return false;
        }

        if (isPaymentStillOpen(
                paymentTransactionDomainService.findByOrderNumber(ticketOrderResponse.getOrderNumber()))) {
            log.info("Order {} has an open payment, cannot cancel", ticketOrderResponse.getOrderNumber());
            return false;
        }

        return handleCancelOrderWithoutUserId(ticketOrderResponse);
    }

    private void restoreStockTicketOrder(String ticketId, int quantity) {
        log.info("Restoring stock ticketId: {}, quantity: {}", ticketId, quantity);

        try {
            boolean isStockRecoverDatabase = ticketOrderDomainService.increaseStock(ticketId, quantity);

            if (!isStockRecoverDatabase) {
                throw new IllegalAccessException("Failed to restore stock ticketId: " + ticketId);
            }

            boolean isStockRecoveredRedis = stockOrderCacheService.increaseStockCacheByLUA(ticketId, quantity);

            if (!isStockRecoveredRedis) {
                log.warn("Redis stock recovery failed (Inconsistency), ticket: {}", ticketId);
                stockOrderCacheService.addStockAvailableToCache(ticketId);
            }

        } catch (Exception e) {
            log.error("Failed to restore stock ticketId: {}, quantity: {}", ticketId, quantity, e);
            throw new RuntimeException(e);
        }
    }

    private String genEventCancelKeyLock(String orderNumber) {
        return "LOCK:PAYMENT:" + orderNumber;
    }

    private boolean isPaymentStillOpen(PaymentTransaction transaction) {
        return transaction != null
                && transaction.getPaymentStatus() == 1
                && transaction.getCreatedAt() != null
                && transaction.getCreatedAt().isAfter(
                        LocalDateTime.now(ZoneId.systemDefault()).minusMinutes(PAYMENT_GATEWAY_TIMEOUT_MINUTES));
    }

    private MyOrderResponse toMyOrder(TicketOrderResponse order) {
        TicketDetailResponse ticketClass = ticketDetailAppService.getTicketDetail(order.getTicketId(), null);
        Ticket event = ticketClass == null ? null : ticketDomainService.getTicketById(ticketClass.getActivityId());
        return MyOrderResponse.builder()
                .orderNumber(order.getOrderNumber())
                .status(order.getOrderStatus())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .orderDate(order.getOrderDate())
                .expiresAt(order.getExpiresAt())
                .ticketId(event == null ? null : event.getId())
                .eventName(event == null ? null : event.getName())
                .artist(event == null ? null : event.getArtist())
                .city(event == null ? null : event.getCity())
                .imageUrl(event == null ? null : event.getImageUrl())
                .eventStart(event == null ? null : event.getStartTime())
                .ticketClass(ticketClass == null ? null : ticketClass.getName())
                .seats(seatLabels(order.getOrderNumber()))
                .build();
    }
}
