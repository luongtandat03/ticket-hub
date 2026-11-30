/*
 * @ (#) GoogleGatewayService.java       1.0     11/1/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.gateway;
/*
 * @author: Luong Tan Dat
 * @date: 11/1/2026
 */

import vn.tphcm.ddd.domain.model.GoogleUserInfo;

public interface GoogleGatewayService {
    GoogleUserInfo exchangeAndVerify(String code, String expectedNonce, String codeVerifier);

    String authorizationUrl(String state, String nonce, String codeVerifier);
}
