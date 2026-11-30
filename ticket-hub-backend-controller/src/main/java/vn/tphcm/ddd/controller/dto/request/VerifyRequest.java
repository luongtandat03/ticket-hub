/*
 * @ (#) VerifyRequest.java       1.0     9/23/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 9/23/2026
 */

import jakarta.validation.constraints.Email;
import lombok.Getter;

@Getter
public class VerifyRequest {
    @Email
    private String email;

    private String code;
}
