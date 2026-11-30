/*
 * @ (#) PostDomainServiceImpl.java       1.0     11/26/2026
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
import vn.tphcm.ddd.domain.model.Post;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.repository.PostRepository;
import vn.tphcm.ddd.domain.service.PostDomainService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostDomainServiceImpl implements PostDomainService {
    private final PostRepository postRepository;

    @Override
    public Post save(Post post) {
        return postRepository.save(post);
    }

    @Override
    public Post findBySlug(String slug) {
        return postRepository.findBySlug(slug);
    }

    @Override
    public PageSlice<Post> search(String q, boolean oldestFirst, int page, int size) {
        return postRepository.search(q, oldestFirst, page, size);
    }

    @Override
    public List<Post> findPopular(int limit) {
        return postRepository.findPopular(limit);
    }

    @Override
    public void incrementViews(String id) {
        postRepository.incrementViews(id);
    }
}
