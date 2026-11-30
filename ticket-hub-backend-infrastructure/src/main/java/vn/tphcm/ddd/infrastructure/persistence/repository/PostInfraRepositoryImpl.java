/*
 * @ (#) PostInfraRepositoryImpl.java       1.0     11/26/2026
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import vn.tphcm.ddd.domain.model.Post;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.repository.PostRepository;
import vn.tphcm.ddd.infrastructure.persistence.mapper.PostJPAMapper;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PostInfraRepositoryImpl implements PostRepository {
    private final PostJPAMapper postJPAMapper;

    @Override
    public Post save(Post post) {
        return postJPAMapper.save(post);
    }

    @Override
    public Post findBySlug(String slug) {
        return postJPAMapper.findBySlug(slug).orElse(null);
    }

    @Override
    public PageSlice<Post> search(String q, boolean oldestFirst, int page, int size) {
        Sort sort = Sort.by(oldestFirst ? Sort.Direction.ASC : Sort.Direction.DESC, "publishedAt");
        Page<Post> result = postJPAMapper.findByStatusAndTitleContainingIgnoreCase(1, q, PageRequest.of(page, size, sort));
        return new PageSlice<>(result.getContent(), result.hasNext());
    }

    @Override
    public List<Post> findPopular(int limit) {
        return postJPAMapper.findByStatusOrderByViewCountDesc(1, PageRequest.of(0, limit));
    }

    @Override
    public void incrementViews(String id) {
        postJPAMapper.incrementViews(id);
    }
}
