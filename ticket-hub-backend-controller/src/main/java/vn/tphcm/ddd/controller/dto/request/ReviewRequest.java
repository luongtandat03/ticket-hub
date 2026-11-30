/*
 * @ (#) ReviewRequest.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class ReviewRequest {
    @Min(1)
    @Max(5)
    private int rating;

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(min = 5, max = 1000)
    private String comment;

}
