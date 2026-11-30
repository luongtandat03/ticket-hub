/*
 * @ (#) ShowSeatDomainService.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;

import vn.tphcm.ddd.domain.model.ShowSeat;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

public interface ShowSeatDomainService {
    List<ShowSeat> saveAll(List<ShowSeat> seats);

    List<ShowSeat> findByShowId(String showId);

    List<ShowSeat> findByHold(String holdId, String userId);

    List<ShowSeat> findByOrderNumber(String orderNumber);

    long countFree(String showId, LocalDateTime now);

    int hold(String showId, Collection<String> seatIds, String holdId, String userId, LocalDateTime now, LocalDateTime until);

    int releaseUserHolds(String showId, String userId);

    int releaseHold(String holdId, String userId);

    int bindOrder(String holdId, String userId, String orderNumber, LocalDateTime now, LocalDateTime until);

    int releaseOrder(String orderNumber);

    int markSold(String orderNumber);
}
