/*
 * @ (#) ReviewInfraRepositoryImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.Review;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.repository.ReviewRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.ReviewJPAMapper;

@Repository
@RequiredArgsConstructor
public class ReviewInfraRepositoryImpl implements ReviewRepository {
    private final ReviewJPAMapper reviewJPAMapper;

    @Override
    public Review save(Review review) {
        return reviewJPAMapper.save(review);
    }

    @Override
    public Review findById(String id) {
        return reviewJPAMapper.findById(id).orElse(null);
    }

    @Override
    public PageSlice<Review> findByStatus(int status, int page, int size) {
        Page<Review> result = reviewJPAMapper.findByStatusOrderByCreatedAtDesc(status, PageRequest.of(page, size));
        return new PageSlice<>(result.getContent(), result.hasNext());
    }
}
