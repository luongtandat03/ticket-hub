/*
 * @ (#) PostController.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.PostResponse;
import vn.tphcm.ddd.application.dto.response.PostSummaryResponse;
import vn.tphcm.ddd.application.service.post.PostAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.CreatePostRequest;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostAppService postAppService;

    @GetMapping
    public ApiResponse<PageResponse<PostSummaryResponse>> list(@RequestParam(value = "q", required = false) String q,
                                                               @RequestParam(value = "sort", defaultValue = "newest") String sort,
                                                               @RequestParam(value = "page", defaultValue = "0") int page,
                                                               @RequestParam(value = "size", defaultValue = "12") int size) {
        return ApiResponse.ok("Get posts success", postAppService.listPosts(q, sort, page, size));
    }

    @GetMapping("/popular")
    public ApiResponse<List<PostSummaryResponse>> popular(@RequestParam(value = "limit", defaultValue = "5") int limit) {
        return ApiResponse.ok("Get popular posts success", postAppService.popularPosts(limit));
    }

    @GetMapping("/{slug}")
    public ApiResponse<PostResponse> get(@PathVariable("slug") String slug) {
        return ApiResponse.ok("Get post success", postAppService.getPost(slug));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public ApiResponse<PostResponse> create(@Valid @RequestBody CreatePostRequest request) {
        return ApiResponse.ok("Create post success",
                postAppService.createPost(new PostAppService.PostCommand(
                request.getSlug(), request.getTitle(), request.getSubtitle(), request.getExcerpt(), request.getCoverUrl(),
                request.getAuthorName(), request.getAuthorAvatar(), request.getReadMinutes(), request.getSections())));
    }
}
