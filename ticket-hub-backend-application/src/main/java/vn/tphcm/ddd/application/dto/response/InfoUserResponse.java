/*
 * @ (#) InfoUser.java       1.0     11/19/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.dto.response;
/*
 * @author: Luong Tan Dat
 * @date: 11/19/2026
 */

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InfoUserResponse {
    private String email;
    private String username;
    private String phoneNumber;
}
