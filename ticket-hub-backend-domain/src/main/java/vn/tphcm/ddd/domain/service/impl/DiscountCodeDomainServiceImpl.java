/*
 * @ (#) DiscountCodeDomainServiceImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.tphcm.ddd.domain.model.DiscountCode;
import vn.tphcm.ddd.domain.repository.DiscountCodeRepository;
import vn.tphcm.ddd.domain.service.DiscountCodeDomainService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DiscountCodeDomainServiceImpl implements DiscountCodeDomainService {
    private final DiscountCodeRepository discountCodeRepository;

    @Override
    public DiscountCode findByCode(String code) {
        return discountCodeRepository.findByCode(code);
    }

    @Override
    public int consume(String code, LocalDateTime now) {
        return discountCodeRepository.consume(code, now);
    }
}
