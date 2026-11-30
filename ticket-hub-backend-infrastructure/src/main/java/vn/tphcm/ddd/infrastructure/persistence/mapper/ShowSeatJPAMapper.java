/*
 * @ (#) ShowSeatJPAMapper.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.domain.model.ShowSeat;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */
public interface ShowSeatJPAMapper extends JpaRepository<ShowSeat, String> {
    String FREE = "(s.status = 0 or (s.status = 1 and s.heldUntil < :now and s.orderNumber is null))";

    List<ShowSeat> findByShowIdOrderBySectionAscRowLabelAscSeatNumberAsc(String showId);

    List<ShowSeat> findByHoldIdAndHeldBy(String holdId, String heldBy);

    List<ShowSeat> findByOrderNumber(String orderNumber);


    @Query("select count(s) from ShowSeat s where s.showId = :showId and " + FREE)
    long countFree(@Param("showId") String showId, @Param("now") LocalDateTime now);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = 1, s.holdId = :holdId, s.heldBy = :userId, s.heldUntil = :until " +
            "where s.showId = :showId and s.id in :seatIds and " + FREE)
    int hold(@Param("showId") String showId,
             @Param("seatIds") Collection<String> seatIds,
             @Param("holdId") String holdId,
             @Param("userId") String userId,
             @Param("now") LocalDateTime now,
             @Param("until") LocalDateTime until);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = 0, s.holdId = null, s.heldBy = null, s.heldUntil = null " +
            "where s.showId = :showId and s.heldBy = :userId and s.status = 1 and s.orderNumber is null")
    int releaseUserHolds(@Param("showId") String showId, @Param("userId") String userId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = 0, s.holdId = null, s.heldBy = null, s.heldUntil = null " +
            "where s.holdId = :holdId and s.heldBy = :userId and s.status = 1 and s.orderNumber is null")
    int releaseHold(@Param("holdId") String holdId, @Param("userId") String userId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.orderNumber = :orderNumber, s.heldUntil = :until " +
            "where s.holdId = :holdId and s.heldBy = :userId and s.status = 1 and s.orderNumber is null and s.heldUntil >= :now")
    int bindOrder(@Param("holdId") String holdId, @Param("userId") String userId, @Param("orderNumber") String orderNumber,
                  @Param("now") LocalDateTime now, @Param("until") LocalDateTime until);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = 0, s.holdId = null, s.heldBy = null, s.heldUntil = null, s.orderNumber = null " +
            "where s.orderNumber = :orderNumber and s.status = 1")
    int releaseOrder(@Param("orderNumber") String orderNumber);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShowSeat s set s.status = 2, s.heldUntil = null where s.orderNumber = :orderNumber and s.status = 1")
    int markSold(@Param("orderNumber") String orderNumber);
}
