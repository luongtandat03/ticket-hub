/*
 * @ (#) DiscountCodeDomainService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import vn.tphcm.ddd.domain.model.DiscountCode;

import java.time.LocalDateTime;

public interface DiscountCodeDomainService {
     DiscountCode findByCode(String code);
     int consume(String code, LocalDateTime now);
}
