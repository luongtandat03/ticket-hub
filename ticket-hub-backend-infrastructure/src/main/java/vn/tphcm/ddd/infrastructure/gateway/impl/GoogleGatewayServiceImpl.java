/*
 * @ (#) GoogleGatewayServiceImpl.java       1.0     11/2/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.infrastructure.gateway.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import vn.tphcm.ddd.domain.model.GoogleUserInfo;
import vn.tphcm.ddd.infrastructure.gateway.GoogleGatewayService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Set;

/*
 * @author: Luong Tan Dat
 * @date: 11/2/2026
 */

@Service
@RequiredArgsConstructor
public class GoogleGatewayServiceImpl implements GoogleGatewayService {
    private static final Set<String> GOOGLE_ISSUERS = Set.of(
            "https://accounts.google.com",
            "acounts.google.com");

    @Value("${app.oauth.google.redirect-uri}")
    private String redirectUri;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;

    private final RestTemplate restTemplate;
    private final NimbusJwtDecoder nimbusJwtDecoder;

    @Override
    public GoogleUserInfo exchangeAndVerify(String code, String expectedNonce, String codeVerifier) {
        if (!StringUtils.hasText(code) || !StringUtils.hasText(codeVerifier) || !StringUtils.hasText(expectedNonce)) {
            throw new BadCredentialsException("Missing Google login data");
        }

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        params.add("grant_type", "authorization_code");
        params.add("code", code);
        params.add("code_verifier", codeVerifier);
        params.add("redirect_uri", redirectUri);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);

        Jwt idToken;

        try {
            GoogleTokenResponse token = restTemplate.postForObject(
                    "https://oauth2.googleapis.com/token", params, GoogleTokenResponse.class
            );

            assert token != null;
            idToken = nimbusJwtDecoder.decode(token.idToken());
        } catch (RestClientException | JwtException e) {
            throw new BadCredentialsException("Google login failed", e);
        }

        if (!GOOGLE_ISSUERS.contains(idToken.getClaimAsString("iss"))
                || !idToken.getAudience().contains(clientId)
                || !expectedNonce.equals(idToken.getClaimAsString("nonce"))
                || !Boolean.TRUE.equals(idToken.getClaimAsBoolean("email_verified"))) {
            throw new BadCredentialsException("Invalid Google id_token");
        }

        return new GoogleUserInfo(idToken.getSubject(), idToken.getClaimAsString("email"), idToken.getClaimAsString("name"));
    }

    @Override
    public String authorizationUrl(String state, String nonce, String codeVerifier) {
        return UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/v2/auth")
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", "openid email profile")
                .queryParam("state", state)
                .queryParam("nonce", nonce)
                .queryParam("code_challenge", challenge(codeVerifier))
                .queryParam("code_challenge_method", "S256")
                .build().encode().toUriString();
    }

    private String challenge(String codeVerifier) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GoogleTokenResponse(@JsonProperty("id_token") String idToken) {
    }

}
