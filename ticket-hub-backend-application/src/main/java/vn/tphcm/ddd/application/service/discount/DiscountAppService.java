/*
 * @ (#) DiscountAppService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.discount;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import vn.tphcm.ddd.application.dto.response.DiscountResponse;

import java.math.BigDecimal;

public interface DiscountAppService {
    DiscountResponse check(String code, BigDecimal amount);

    DiscountResponse apply(String code, BigDecimal amount);

}
