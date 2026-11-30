/*
 * @ (#) SeatAppServiceImpl.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.show.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.response.HoldResponse;
import vn.tphcm.ddd.application.dto.response.SeatBookingResponse;
import vn.tphcm.ddd.application.dto.response.SeatResponse;
import vn.tphcm.ddd.application.dto.response.ShowResponse;
import vn.tphcm.ddd.application.exception.ConflictException;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.exception.NotFoundException;
import vn.tphcm.ddd.application.schedule.OrderCancelSchedule;
import vn.tphcm.ddd.application.service.order.cache.StockOrderCacheService;
import vn.tphcm.ddd.application.service.show.ShowAppService;
import vn.tphcm.ddd.domain.model.*;
import vn.tphcm.ddd.domain.service.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "SEAT-APP-SERVICE")
public class ShowAppServiceImpl implements ShowAppService {
    private static final Duration HOLD_TIME = Duration.ofMinutes(10);
    private static final int MAX_SEATS_PER_HOLD = 10;
    private static final String ORDER_PREFIX = "OKS-SGN";
    private static final String SEAT_TERMINAL = "SEAT-SGN";
    private static final DateTimeFormatter YEAR_MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    private final TicketShowDomainService ticketShowDomainService;
    private final ShowSeatDomainService showSeatDomainService;
    private final TicketDomainService ticketDomainService;
    private final TicketDetailDomainService ticketDetailDomainService;
    private final TicketOrderDomainService ticketOrderDomainService;
    private final OrderDeductionDomainService orderDeductionDomainService;
    private final StockOrderCacheService stockOrderCacheService;
    private final OrderCancelSchedule orderCancelSchedule;
    private final TransactionTemplate transactionTemplate;

    @Override
    public List<ShowResponse> getShows(String ticketId) {
        BigDecimal minPrice = prices(classesOf(ticketId)).values().stream()
                .filter(price -> price.signum() > 0)
                .min(Comparator.naturalOrder())
                .orElse(null);
        return ticketShowDomainService.findByTicketId(ticketId).stream()
                .map(show -> ShowResponse.builder()
                        .id(show.getId())
                        .startTime(show.getStartTime())
                        .available(showSeatDomainService.countFree(show.getId(),
                                LocalDateTime.now(ZoneId.systemDefault())))
                        .minPrice(minPrice)
                        .build())
                .toList();
    }

    @Override
    public List<SeatResponse> getSeats(String showId) {
        TicketShow show = requireShow(showId);

        Map<String, TicketDetail> classes = classesOf(show.getTicketId());
        Map<String, BigDecimal> prices = prices(classes);
        String user = currentUserId();

        return showSeatDomainService.findByShowId(showId).stream()
                .map(seat -> toResponse(seat, classes, prices, user, LocalDateTime.now(ZoneId.systemDefault())))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HoldResponse hold(String showId, List<String> seatIds) {
        String userId = currentUserId();

        Set<String> ids = new LinkedHashSet<>(seatIds);

        if (ids.isEmpty() || ids.size() > MAX_SEATS_PER_HOLD) {
            throw new InvalidInputException("Pick between 1 and " + MAX_SEATS_PER_HOLD + " seats");
        }

        TicketShow show = requireShow(showId);
        List<ShowSeat> seats = showSeatDomainService.findByShowId(showId).stream()
                .filter(seat -> ids.contains(seat.getId()))
                .toList();

        if (seats.size() != ids.size()) {
            throw new NotFoundException("Some seats do not belong to this show");
        }

        if (seats.stream().map(ShowSeat::getTicketItemId).distinct().count() > 1) {
            throw new InvalidInputException("Pick seats of one ticket class per booking");
        }

        showSeatDomainService.releaseUserHolds(showId, userId);
        String holdId = UuidCreator.getTimeOrderedEpoch().toString();

        if (showSeatDomainService.hold(showId, ids, holdId, userId, LocalDateTime.now(ZoneId.systemDefault()),
                LocalDateTime.now(ZoneId.systemDefault()).plus(HOLD_TIME)) != ids.size()) {
            throw new ConflictException("Some of these seats were just taken, please pick again");
        }

        Map<String, TicketDetail> classes = classesOf(show.getTicketId());
        Map<String, BigDecimal> prices = prices(classes);
        List<SeatResponse> held = showSeatDomainService.findByHold(holdId, userId).stream()
                .map(seat -> toResponse(seat, classes, prices, userId, LocalDateTime.now(ZoneId.systemDefault())))
                .toList();

        return HoldResponse.builder()
                .holdId(holdId)
                .expiresAt(LocalDateTime.now(ZoneId.systemDefault()).plus(HOLD_TIME))
                .seats(held)
                .total(held.stream().map(SeatResponse::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
    }

    @Override
    public void releaseHold(String holdId) {
        showSeatDomainService.releaseHold(holdId, requireUserId());
    }

    @Override
    public SeatBookingResponse book(String holdId) {
        String userId = currentUserId();
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());

        List<ShowSeat> seats = showSeatDomainService.findByHold(holdId, userId).stream()
                .filter(seat -> seat.getStatus() == 1 && seat.getOrderNumber() == null
                        && !seat.getHeldUntil().isBefore(now))
                .toList();

        if (seats.isEmpty()) {
            throw new ConflictException(
                    "Your seat hold has expired or was already booked, please pick the seats again");
        }

        String itemId = seats.getFirst().getTicketItemId();
        int quantity = seats.size();
        long unitPrice = stockOrderCacheService.getEffectivePrice(itemId);
        if (unitPrice <= 0) {
            throw new InvalidInputException("This ticket class has no price");
        }
        String orderNumber = ORDER_PREFIX + "-" + System.currentTimeMillis() + "-" + userId.replace("-", "");
        String yearMonth = now.format(YEAR_MONTH);
        LocalDateTime expiresAt = now.plusMinutes(OrderCancelSchedule.PAYMENT_TIMEOUT_MINUTES);
        TicketOrder order = TicketOrder.builder()
                .ticketId(itemId)
                .quantity(quantity)
                .userId(userId)
                .orderNumber(orderNumber)
                .totalAmount(BigDecimal.valueOf(unitPrice * quantity))
                .orderStatus(0)
                .terminalId(SEAT_TERMINAL)
                .orderNotes("Seats -> Pending")
                .build();

        transactionTemplate.executeWithoutResult(status -> {
            orderDeductionDomainService.insertOrder(yearMonth, order);
            if (!ticketOrderDomainService.decreaseStock(itemId, quantity)) {
                throw new ConflictException("This ticket class is sold out");
            }
            if (showSeatDomainService.bindOrder(holdId, userId, orderNumber, now, expiresAt) != quantity) {
                throw new ConflictException("Your seat hold has expired, please pick the seats again");
            }
        });

        stockOrderCacheService.decreaseStockCache(itemId, quantity);
        try {
            orderCancelSchedule.scheduleTimeout(orderNumber, yearMonth, itemId, quantity);
        } catch (Exception e) {
            log.error("book: scheduleTimeout failed, the safety-net job will cancel {}", orderNumber, e);
        }
        log.info("book: hold {} -> order {} ({} seats)", holdId, orderNumber, quantity);
        return SeatBookingResponse.builder()
                .orderNumber(orderNumber)
                .totalAmount(order.getTotalAmount())
                .expiresAt(expiresAt)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShowResponse createShow(String ticketId, LocalDateTime startTime, List<SeatBlock> blocks) {
        if (ticketDomainService.getTicketById(ticketId) == null) {
            throw new NotFoundException("Ticket not found");
        }
        Set<String> classIds = classesOf(ticketId).keySet();
        for (SeatBlock block : blocks) {
            if (!classIds.contains(block.ticketItemId())) {
                throw new InvalidInputException(
                        "Ticket class " + block.ticketItemId() + " does not belong to this ticket");
            }
        }

        TicketShow show = ticketShowDomainService
                .save(TicketShow.builder().ticketId(ticketId).startTime(startTime).status(1).build());
        List<ShowSeat> seats = new ArrayList<>();
        for (SeatBlock block : blocks) {
            for (SeatRow row : block.rows()) {
                for (int number = 1; number <= row.seats(); number++) {
                    seats.add(ShowSeat.builder()
                            .showId(show.getId())
                            .ticketItemId(block.ticketItemId())
                            .section(block.section())
                            .rowLabel(row.label())
                            .seatNumber(number)
                            .status(0)
                            .build());
                }
            }
        }
        showSeatDomainService.saveAll(seats);
        return ShowResponse.builder().id(show.getId()).startTime(startTime).available(seats.size()).build();
    }

    private TicketShow requireShow(String showId) {
        TicketShow show = ticketShowDomainService.findById(showId);
        if (show == null) {
            throw new NotFoundException("Show not found");
        }
        return show;
    }

    private Map<String, TicketDetail> classesOf(String ticketId) {
        return ticketDetailDomainService.getTicketDefaultByActivity(ticketId).stream()
                .collect(Collectors.toMap(TicketDetail::getId, Function.identity()));
    }

    private Map<String, BigDecimal> prices(Map<String, TicketDetail> classes) {
        return classes.keySet().stream()
                .collect(Collectors.toMap(Function.identity(),
                        id -> BigDecimal.valueOf(stockOrderCacheService.getEffectivePrice(id))));
    }

    private static String currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof User user ? user.getId() : null;
    }

    private static SeatResponse toResponse(ShowSeat seat, Map<String, TicketDetail> classes,
            Map<String, BigDecimal> prices,
            String me, LocalDateTime now) {
        TicketDetail ticketClass = classes.get(seat.getTicketItemId());
        return SeatResponse.builder()
                .id(seat.getId())
                .section(seat.getSection())
                .row(seat.getRowLabel())
                .number(seat.getSeatNumber())
                .ticketItemId(seat.getTicketItemId())
                .ticketClass(ticketClass == null ? null : ticketClass.getName())
                .price(prices.get(seat.getTicketItemId()))
                .state(state(seat, me, now))
                .build();
    }

    private static String state(ShowSeat seat, String me, LocalDateTime now) {
        boolean held = seat.getStatus() == 1
                && (seat.getOrderNumber() != null || !seat.getHeldUntil().isBefore(now));
        if (seat.getStatus() == 2 || (held && !Objects.equals(seat.getHeldBy(), me))) {
            return "RESERVED";
        }
        return held ? "MINE" : "AVAILABLE";
    }

    private static String requireUserId() {
        String userId = currentUserId();
        if (userId == null) {
            throw new AccessDeniedException("Please log in first");
        }
        return userId;
    }

}
