/*
 * @ (#) PostDomainService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.domain.service;

import vn.tphcm.ddd.domain.model.Post;
import vn.tphcm.ddd.domain.repository.PageSlice;

import java.util.List;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
public interface PostDomainService {
    Post save(Post post);

    Post findBySlug(String slug);

    PageSlice<Post> search(String q, boolean oldestFirst, int page, int size);

    List<Post> findPopular(int limit);

    void incrementViews(String id);
}
