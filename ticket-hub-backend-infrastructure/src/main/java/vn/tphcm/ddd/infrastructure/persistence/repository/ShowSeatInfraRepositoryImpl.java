/*
 * @ (#) ShowSeatInfraRepositoryImpl.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.ShowSeat;
import vn.tphcm.ddd.domain.repository.ShowSeatRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.ShowSeatJPAMapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ShowSeatInfraRepositoryImpl implements ShowSeatRepository {
    private final ShowSeatJPAMapper showSeatJPAMapper;

    @Override
    public List<ShowSeat> saveAll(List<ShowSeat> seats) {
        return showSeatJPAMapper.saveAll(seats);
    }

    @Override
    public List<ShowSeat> findByShowId(String showId) {
        return showSeatJPAMapper.findByShowIdOrderBySectionAscRowLabelAscSeatNumberAsc(showId);
    }

    @Override
    public List<ShowSeat> findByHold(String holdId, String userId) {
        return showSeatJPAMapper.findByHoldIdAndHeldBy(holdId, userId);
    }

    @Override
    public List<ShowSeat> findByOrderNumber(String orderNumber) {
        return showSeatJPAMapper.findByOrderNumber(orderNumber);
    }

    @Override
    public long countFree(String showId, LocalDateTime now) {
        return showSeatJPAMapper.countFree(showId, now);
    }

    @Override
    public int hold(String showId, Collection<String> seatIds, String holdId, String userId, LocalDateTime now, LocalDateTime until) {
        return showSeatJPAMapper.hold(showId, seatIds, holdId, userId, now, until);
    }

    @Override
    public int releaseUserHolds(String showId, String userId) {
        return showSeatJPAMapper.releaseUserHolds(showId, userId);
    }

    @Override
    public int releaseHold(String holdId, String userId) {
        return showSeatJPAMapper.releaseHold(holdId, userId);
    }

    @Override
    public int bindOrder(String holdId, String userId, String orderNumber, LocalDateTime now, LocalDateTime until) {
        return showSeatJPAMapper.bindOrder(holdId, userId, orderNumber, now, until);
    }

    @Override
    public int releaseOrder(String orderNumber) {
        return showSeatJPAMapper.releaseOrder(orderNumber);
    }

    @Override
    public int markSold(String orderNumber) {
        return showSeatJPAMapper.markSold(orderNumber);
    }
}
