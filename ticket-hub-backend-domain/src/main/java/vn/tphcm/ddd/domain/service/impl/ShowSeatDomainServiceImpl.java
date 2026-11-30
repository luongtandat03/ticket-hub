/*
 * @ (#) ShowSeatDomainServiceImpl.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.domain.model.ShowSeat;
import vn.tphcm.ddd.domain.repository.ShowSeatRepository;
import vn.tphcm.ddd.domain.service.ShowSeatDomainService;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowSeatDomainServiceImpl implements ShowSeatDomainService {
    private final ShowSeatRepository showSeatRepository;

    @Override
    public List<ShowSeat> saveAll(List<ShowSeat> seats) {
        return showSeatRepository.saveAll(seats);
    }

    @Override
    public List<ShowSeat> findByShowId(String showId) {
        return showSeatRepository.findByShowId(showId);
    }

    @Override
    public List<ShowSeat> findByHold(String holdId, String userId) {
        return showSeatRepository.findByHold(holdId, userId);
    }

    @Override
    public List<ShowSeat> findByOrderNumber(String orderNumber) {
        return showSeatRepository.findByOrderNumber(orderNumber);
    }

    @Override
    public long countFree(String showId, LocalDateTime now) {
        return showSeatRepository.countFree(showId, now);
    }

    @Override
    public int hold(String showId, Collection<String> seatIds, String holdId, String userId, LocalDateTime now,
            LocalDateTime until) {
        return showSeatRepository.hold(showId, seatIds, holdId, userId, now, until);
    }

    @Override
    public int releaseUserHolds(String showId, String userId) {
        return showSeatRepository.releaseUserHolds(showId, userId);
    }

    @Override
    public int releaseHold(String holdId, String userId) {
        return showSeatRepository.releaseHold(holdId, userId);
    }

    @Override
    public int bindOrder(String holdId, String userId, String orderNumber, LocalDateTime now, LocalDateTime until) {
        return showSeatRepository.bindOrder(holdId, userId, orderNumber, now, until);
    }

    @Override
    public int releaseOrder(String orderNumber) {
        return showSeatRepository.releaseOrder(orderNumber);
    }

    @Override
    public int markSold(String orderNumber) {
        return showSeatRepository.markSold(orderNumber);
    }
}
