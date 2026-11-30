/*
 * @ (#) CreatePostRequest.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import vn.tphcm.ddd.domain.model.PostSection;

import java.util.List;

@Getter
public class CreatePostRequest {
    @NotBlank
    @Size(max = 150)
    @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*", message = "use lower-case words joined by -")
    private String slug;

    @NotBlank
    @Size(max = 150)
    private String title;

    @Size(max = 255)
    private String subtitle;

    @Size(max = 500)
    private String excerpt;

    @Size(max = 500)
    private String coverUrl;

    @Size(max = 100)
    private String authorName;

    @Size(max = 500)
    private String authorAvatar;

    @Min(1)
    private int readMinutes;

    private List<PostSection> sections;
}
