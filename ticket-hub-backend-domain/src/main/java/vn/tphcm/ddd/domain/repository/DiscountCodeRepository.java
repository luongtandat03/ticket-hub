/*
 * @ (#) DiscountCodeRepository.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.repository;

import vn.tphcm.ddd.domain.model.DiscountCode;

import java.time.LocalDateTime;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
public interface DiscountCodeRepository {
    DiscountCode findByCode(String code);

    int consume(String code, LocalDateTime now);
}
