/*
 * @ (#) ReviewJPAMapper.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.tphcm.ddd.domain.model.Review;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
public interface ReviewJPAMapper extends JpaRepository<Review, String> {
    Page<Review> findByStatusOrderByCreatedAtDesc(int status, Pageable pageable);
}
