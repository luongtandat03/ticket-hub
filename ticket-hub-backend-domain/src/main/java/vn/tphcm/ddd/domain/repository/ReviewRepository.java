/*
 * @ (#) ReviewRepository.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.repository;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import vn.tphcm.ddd.domain.model.Review;

public interface ReviewRepository {
    Review save(Review review);

    Review findById(String id);

    PageSlice<Review> findByStatus(int status, int page, int size);

}
