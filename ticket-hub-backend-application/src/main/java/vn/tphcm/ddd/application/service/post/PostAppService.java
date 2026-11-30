/*
 * @ (#) PostAppService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.post;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.PostResponse;
import vn.tphcm.ddd.application.dto.response.PostSummaryResponse;
import vn.tphcm.ddd.domain.model.PostSection;

import java.util.List;

public interface PostAppService {
    PageResponse<PostSummaryResponse> listPosts(String q, String sort, int page, int size);

    PostResponse getPost(String slug);

    List<PostSummaryResponse> popularPosts(int limit);

    PostResponse createPost(PostCommand command);

    record PostCommand(String slug, String title, String subtitle, String excerpt, String coverUrl, String authorName,
                       String authorAvatar, int readMinutes, List<PostSection> sections) {
    }
}
