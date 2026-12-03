/*
 * @ (#) NewletterRequest.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class NewsletterRequest {
    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

}
