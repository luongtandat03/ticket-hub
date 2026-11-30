/*
 * @ (#) DiscountCodeJPAMapper.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.tphcm.ddd.domain.model.DiscountCode;

import java.time.LocalDateTime;
import java.util.Optional;

public interface DiscountCodeJPAMapper extends JpaRepository<DiscountCode, String> {
    Optional<DiscountCode> findByCode(String code);

    @Modifying
    @Query("update DiscountCode d set d.usedCount = d.usedCount + 1 where d.code = :code and d.active = true" +
            " and (d.validFrom is null or d.validFrom <= :now) and (d.validTo is null or d.validTo >= :now)" +
            " and (d.maxUses is null or d.usedCount < d.maxUses)")
    int consume(@Param("code") String code, @Param("now") LocalDateTime now);
}
