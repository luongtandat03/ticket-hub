/*
 * @ (#) PostAppServiceImpl.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.post.impl;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.PostResponse;
import vn.tphcm.ddd.application.dto.response.PostSummaryResponse;
import vn.tphcm.ddd.application.exception.ConflictException;
import vn.tphcm.ddd.application.exception.NotFoundException;
import vn.tphcm.ddd.application.service.post.PostAppService;
import vn.tphcm.ddd.domain.model.Post;
import vn.tphcm.ddd.domain.repository.PageSlice;
import vn.tphcm.ddd.domain.service.PostDomainService;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostAppServiceImpl implements PostAppService {
    private final PostDomainService postDomainService;

    private static final int MAX_PAGE_SIZE = 50;


    @Override
    public PageResponse<PostSummaryResponse> listPosts(String q, String sort, int page, int size) {
        int from = Math.max(page, 0);
        PageSlice<Post> slice = postDomainService.search(q == null ? "" : q.trim(), "oldest".equalsIgnoreCase(sort), from,
                Math.clamp(size, 1, MAX_PAGE_SIZE));
        List<PostSummaryResponse> items = slice.items().stream().map(PostAppServiceImpl::summary).toList();
        return new PageResponse<>(items, slice.hasMore() ? String.valueOf(from + 1) : null, slice.hasMore());

    }

    @Override
    @Transactional
    public PostResponse getPost(String slug) {
        Post post = postDomainService.findBySlug(slug);
        if (post == null || post.getStatus() != 1) {
            throw new NotFoundException("Post not found");
        }
        postDomainService.incrementViews(post.getId());
        return detail(post);
    }

    @Override
    public List<PostSummaryResponse> popularPosts(int limit) {
        return postDomainService.findPopular(Math.clamp(limit, 1, MAX_PAGE_SIZE)).stream().map(PostAppServiceImpl::summary).toList();
    }

    @Override
    @Transactional
    public PostResponse createPost(PostCommand command) {
        if (postDomainService.findBySlug(command.slug()) != null) {
            throw new ConflictException("A post with this slug already exists");
        }
        Post post = postDomainService.save(Post.builder()
                .slug(command.slug())
                .title(command.title())
                .subtitle(command.subtitle())
                .excerpt(command.excerpt())
                .coverUrl(command.coverUrl())
                .authorName(command.authorName())
                .authorAvatar(command.authorAvatar())
                .readMinutes(command.readMinutes())
                .sections(command.sections())
                .publishedAt(LocalDateTime.now(ZoneId.systemDefault()))
                .status(1)
                .build());
        return detail(post);
    }

    private static PostSummaryResponse summary(Post post) {
        return PostSummaryResponse.builder()
                .slug(post.getSlug())
                .title(post.getTitle())
                .excerpt(post.getExcerpt())
                .coverUrl(post.getCoverUrl())
                .authorName(post.getAuthorName())
                .authorAvatar(post.getAuthorAvatar())
                .readMinutes(post.getReadMinutes())
                .publishedAt(post.getPublishedAt())
                .build();
    }

    private static PostResponse detail(Post post) {
        return PostResponse.builder()
                .slug(post.getSlug())
                .title(post.getTitle())
                .subtitle(post.getSubtitle())
                .excerpt(post.getExcerpt())
                .coverUrl(post.getCoverUrl())
                .authorName(post.getAuthorName())
                .authorAvatar(post.getAuthorAvatar())
                .readMinutes(post.getReadMinutes())
                .publishedAt(post.getPublishedAt())
                .sections(post.getSections())
                .build();
    }
}
