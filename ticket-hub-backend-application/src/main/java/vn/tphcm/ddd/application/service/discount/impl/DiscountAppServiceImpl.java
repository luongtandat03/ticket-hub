/*
 * @ (#) DiscountAppServiceImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.discount.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.application.dto.response.DiscountResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.service.discount.DiscountAppService;
import vn.tphcm.ddd.domain.model.DiscountCode;
import vn.tphcm.ddd.domain.service.DiscountCodeDomainService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DiscountAppServiceImpl implements DiscountAppService {
    private final DiscountCodeDomainService discountCodeDomainService;

    @Override
    public DiscountResponse check(String code, BigDecimal amount) {
        return quote(usable(code), amount);
    }

    @Override
    public DiscountResponse apply(String code, BigDecimal amount) {
        DiscountCode discount = usable(code);
        if (discountCodeDomainService.consume(discount.getCode(), LocalDateTime.now(ZoneId.systemDefault())) == 0) {
            throw new InvalidInputException("This code is not valid");
        }
        return quote(discount, amount);

    }

    private DiscountCode usable(String code) {
        DiscountCode discount = code == null ? null : discountCodeDomainService.findByCode(code.trim().toUpperCase(Locale.ROOT));
        LocalDateTime now = LocalDateTime.now(ZoneId.systemDefault());
        if (discount == null || !discount.isActive()
                || (discount.getValidFrom() != null && now.isBefore(discount.getValidFrom()))
                || (discount.getValidTo() != null && now.isAfter(discount.getValidTo()))
                || (discount.getMaxUses() != null && discount.getUsedCount() >= discount.getMaxUses())) {
            throw new InvalidInputException("This code is not valid");
        }
        return discount;
    }

    static DiscountResponse quote(DiscountCode discount, BigDecimal amount) {
        BigDecimal off = amount.multiply(BigDecimal.valueOf(discount.getPercentOff()))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN);
        return DiscountResponse.builder()
                .code(discount.getCode())
                .percentOff(discount.getPercentOff())
                .discount(off)
                .total(amount.subtract(off))
                .build();
    }

}
