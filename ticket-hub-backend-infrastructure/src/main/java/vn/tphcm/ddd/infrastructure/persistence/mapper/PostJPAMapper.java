/*
 * @ (#) PostJPAMapper.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.persistence.mapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.domain.model.Post;

import java.util.List;
import java.util.Optional;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
public interface PostJPAMapper extends JpaRepository<Post, String> {
    Optional<Post> findBySlug(String slug);

    Page<Post> findByStatusAndTitleContainingIgnoreCase(int status, String title, Pageable pageable);

    List<Post> findByStatusOrderByViewCountDesc(int status, Pageable pageable);

    @Modifying
    @Transactional
    @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id")
    int incrementViews(@Param("id") String id);

}
