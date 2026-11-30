/*
 * @ (#) GoogleOAuthConfig.java       1.0     10/31/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.config.oauth;
/*
 * @author: Luong Tan Dat
 * @date: 10/31/2026
 */

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;

@Configuration
public class GoogleOAuthConfig {

    @Bean
    public NimbusJwtDecoder googleJwtDecoder(RestTemplate restTemplate){
        return NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .restOperations(restTemplate)
                .build();
    }
}
