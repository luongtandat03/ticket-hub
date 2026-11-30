/*
 * @ (#) ReviewDomainService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;

import vn.tphcm.ddd.domain.model.Review;
import vn.tphcm.ddd.domain.repository.PageSlice;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
public interface ReviewDomainService {
    Review save(Review review);

    Review findById(String id);

    PageSlice<Review> findByStatus(int status, int page, int size);
}
