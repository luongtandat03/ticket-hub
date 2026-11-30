/*
 * @ (#) ReviewDomainServiceImpl.java       1.0     11/26/2026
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
import vn.tphcm.ddd.domain.model.Review;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.repository.ReviewRepository;
import vn.tphcm.ddd.domain.service.ReviewDomainService;

@Service
@RequiredArgsConstructor
public class ReviewDomainServiceImpl implements ReviewDomainService {
    private final ReviewRepository reviewRepository;

    @Override
    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    public Review findById(String id) {
        return reviewRepository.findById(id);
    }

    @Override
    public PageSlice<Review> findByStatus(int status, int page, int size) {
        return reviewRepository.findByStatus(status, page, size);
    }
}
