/*
 * @ (#) GoogleLoginRequest.java       1.0     10/30/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 10/30/2026
 */

import lombok.Getter;

@Getter
public class GoogleLoginRequest {
    private String code;
    private String state;
}
