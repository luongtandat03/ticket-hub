/*
 * @ (#) DiscountCodeInfraRepositoryImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.domain.model.DiscountCode;
import vn.tphcm.ddd.domain.repository.DiscountCodeRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.DiscountCodeJPAMapper;

import java.time.LocalDateTime;

@Repository
@RequiredArgsConstructor
public class DiscountCodeInfraRepositoryImpl implements DiscountCodeRepository {
    private final DiscountCodeJPAMapper discountCodeJPAMapper;

    @Override
    public DiscountCode findByCode(String code) {
        return discountCodeJPAMapper.findByCode(code).orElse(null);
    }

    @Override
    @Transactional
    public int consume(String code, LocalDateTime now) {
        return discountCodeJPAMapper.consume(code, now);
    }
}
