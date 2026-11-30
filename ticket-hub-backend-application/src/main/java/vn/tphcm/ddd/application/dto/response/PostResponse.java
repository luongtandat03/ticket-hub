/*
 * @ (#) PostResponse.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import lombok.Builder;
import lombok.Getter;
import vn.tphcm.ddd.domain.model.PostSection;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class PostResponse {
    private String slug;
    private String title;
    private String subtitle;
    private String excerpt;
    private String coverUrl;
    private String authorName;
    private String authorAvatar;
    private int readMinutes;
    private LocalDateTime publishedAt;
    private List<PostSection> sections;
}
