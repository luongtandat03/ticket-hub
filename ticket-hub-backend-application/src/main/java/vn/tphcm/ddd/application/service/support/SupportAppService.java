/*
 * @ (#) SupportAppService.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.support;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

public interface SupportAppService {
    void sendContactMessage(String name, String email, String phone, String message);

    void subscribe(String email);
}
