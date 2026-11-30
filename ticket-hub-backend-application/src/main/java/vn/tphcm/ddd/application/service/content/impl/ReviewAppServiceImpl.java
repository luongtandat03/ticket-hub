/*
 * @ (#) ReviewAppServiceImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.content.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.ReviewResponse;
import vn.tphcm.ddd.application.exception.NotFoundException;
import vn.tphcm.ddd.application.service.content.ReviewAppService;
import vn.tphcm.ddd.domain.model.Review;
import vn.tphcm.ddd.domain.model.User;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.service.ReviewDomainService;

@Service
@RequiredArgsConstructor
public class ReviewAppServiceImpl implements ReviewAppService {
    private final ReviewDomainService reviewDomainService;

    @Override
    @Transactional
    public void submit(int rating, String name, String email, String comment) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication != null && authentication.getPrincipal() instanceof User user ? user.getId() : null;
        reviewDomainService.save(Review.builder().userId(userId).name(name.trim()).email(email.trim()).rating(rating).comment(comment.trim()).status(0).build());
    }

    @Override
    public PageResponse<ReviewResponse> listShown(int page, int size) {
        return list(1, page, size);
    }

    @Override
    public PageResponse<ReviewResponse> listWaiting(int page, int size) {
        return list(0, page, size);
    }

    private PageResponse<ReviewResponse> list(int status, int page, int size) {
        int from = Math.max(page, 0);
        PageSlice<Review> slice = reviewDomainService.findByStatus(status, from, Math.clamp(size, 1, 50));
        return new PageResponse<>(slice.items().stream().map(review -> ReviewResponse.builder().id(review.getId()).name(review.getName()).rating(review.getRating()).comment(review.getComment()).createdAt(review.getCreatedAt()).build()).toList(), slice.hasMore() ? String.valueOf(from + 1) : null, slice.hasMore());
    }

    @Override
    @Transactional
    public void approve(String reviewId) {
        Review review = reviewDomainService.findById(reviewId);
        if (review == null) {
            throw new NotFoundException("Review not found");
        }
        review.setStatus(1);
        reviewDomainService.save(review);
    }
}
