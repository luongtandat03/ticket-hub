/*
 * @ (#) AuthenticationAppServiceImpl.java       1.0     9/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.authentication.impl;
/*
 * @author: Luong Tan Dat
 * @date: 9/21/2026
 */

import com.alibaba.fastjson.JSON;
import com.github.f4b6a3.uuid.UuidCreator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.response.InfoUserResponse;
import vn.tphcm.ddd.application.dto.response.SignInResponse;
import vn.tphcm.ddd.application.dto.response.UserResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.exception.RateLimitExceededException;
import vn.tphcm.ddd.application.mapper.UserMapper;
import vn.tphcm.ddd.application.service.authentication.AuthenticationAppService;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.domain.model.GoogleUserInfo;
import vn.tphcm.ddd.domain.model.OutboxEvent;
import vn.tphcm.ddd.domain.model.Role;
import vn.tphcm.ddd.domain.model.User;
import vn.tphcm.ddd.domain.repository.OutboxEventRepository;
import vn.tphcm.ddd.domain.repository.RoleRepository;
import vn.tphcm.ddd.domain.service.UserDomainService;
import vn.tphcm.ddd.infrastructure.cache.redis.RedisInfrastructureService;
import vn.tphcm.ddd.infrastructure.distributed.redisson.RateLimiterService;
import vn.tphcm.ddd.infrastructure.gateway.GoogleGatewayService;
import vn.tphcm.ddd.infrastructure.mq.email.EmailMQMessage;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-APP-SERVICE")
public class AuthenticationAppServiceImpl implements AuthenticationAppService {
    private final TokenAppService tokenAppService;
    private final AuthenticationManager authenticationManager;
    private final RedisInfrastructureService redisInfrastructureService;
    private final UserDomainService userDomainService;
    private final TransactionTemplate transactionTemplate;
    private final OutboxEventRepository outboxEventRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final RateLimiterService rateLimiterService;
    private final GoogleGatewayService googleGatewayService;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    @Override
    public SignInResponse login(String username, String password) {
        guard("login:" + username.toLowerCase(), Duration.ofMinutes(5));

        log.info("Get Access Token");

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username, password));
        } catch (BadCredentialsException e) {
            log.error("Authentication failed for user: {}", username, e);
            throw new AccessDeniedException("Invalid username or password");
        } catch (DisabledException e) {
            log.error("Account disabled: {}", e.getMessage());
            throw new AccessDeniedException("Account is disabled");
        } catch (Exception e) {
            log.error("Unexpected error during login: {}", e.getMessage());
            throw new AccessDeniedException("Login failed");
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = (User) authentication.getPrincipal();

        if (user.getStatus() != 1) {
            log.warn("User {} has been disabled", user.getUsername());
            throw new AccessDeniedException("User disabled");
        }

        rateLimiterService.reset("login:" + username.toLowerCase());

        log.info("Authentication successful for user: {}", user.getUsername());
        return genToken(user);
    }

    @Override
    public UserResponse register(String username, String email, String password, String phoneNumber) {
        if (userDomainService.existsByUsername(username)) {
            log.warn("Username {} already exists", username);
            throw new DataIntegrityViolationException("Data is already in use");
        }

        if (userDomainService.existsByEmail(email)) {
            log.warn("Email {} already exists", email);
            throw new DataIntegrityViolationException("Data is already in use");
        }

        if (userDomainService.existsByPhoneNumber(phoneNumber)) {
            log.warn("Phone number {} already exists", phoneNumber);
            throw new DataIntegrityViolationException("Data is already in use");
        }

        String token = "MQ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String code = generateCode();

        String key = generateKeyRedis(code, email);
        redisInfrastructureService.setOTP(key, code);
        String passwordEncode = passwordEncoder.encode(password);

        try {
            User user = transactionTemplate.execute(txStatus -> {
                Role role = roleRepository.findByKey("MEMBER");

                User userRegister = User.builder()
                        .username(username)
                        .email(email)
                        .password(passwordEncode)
                        .phoneNumber(phoneNumber)
                        .status(0)
                        .roles(new ArrayList<>(List.of(role)))
                        .build();

                userDomainService.save(userRegister);

                setOutboxEvent(code, token, userRegister, "VERIFY_EMAIL");

                return userRegister;
            });

            return userMapper.toResponse(user);

        } catch (DataIntegrityViolationException e) {
            log.warn("Registration conflict on unique constraint");
            throw e;
        } catch (Exception e) {
            log.error("Failed to register account", e);
            throw new AccessDeniedException("Registration failed", e);
        }
    }

    @Override
    public SignInResponse confirmCode(String email, String code) {
        User user = checkEmailAndCode(email, code, 0);
        String key = generateKeyRedis(code, email);

        user.setStatus(1);

        userDomainService.save(user);

        redisInfrastructureService.deleteObject(key);

        log.info("Authentication successful for user after confirm code: {}", user.getUsername());
        return genToken(user);
    }

    private SignInResponse genToken(User user) {
        List<String> authorities = user.getAuthorities().stream()
                .map(Object::toString)
                .toList();

        String accessToken = tokenAppService.generateAccessToken(user.getId(), authorities);
        String refreshToken = tokenAppService.generateRefreshToken(user.getId());

        return SignInResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public Void logout(String token) {
        tokenAppService.deletedToken(token);
        return null;
    }

    @Override
    public Void forgotPassword(String email) {
        guard("otp:" + email.toLowerCase(), Duration.ofMinutes(5));

        String code = generateCode();

        String token = "MQ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        User user = userDomainService.findByEmail(email);

        if (user == null || user.getStatus() != 1) {
            return null;
        }

        transactionTemplate.execute(status -> {
            setOutboxEvent(code, token, user, "RESET_PASSWORD");
            return status;
        });

        String key = generateKeyRedis(code, user.getEmail());
        redisInfrastructureService.setOTP(key, code);

        return null;
    }

    @Override
    public Void resendCode(String email) {
        guard("otp:" + email.toLowerCase(), Duration.ofMinutes(5));

        String code = generateCode();

        String token = "MQ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        User user = userDomainService.findByEmail(email);

        if (user == null || user.getStatus() != 0) {
            return null;
        }

        transactionTemplate.execute(status -> {
            setOutboxEvent(code, token, user, "VERIFY_EMAIL");
            return null;
        });

        String key = generateKeyRedis(code, user.getEmail());
        redisInfrastructureService.setOTP(key, code);

        return null;
    }

    @Override
    public Void resetPassword(String email, String code, String newPassword) {
        User user = checkEmailAndCode(email, code, 1);
        String key = generateKeyRedis(code, email);

        String passwordEncode = passwordEncoder.encode(newPassword);

        user.setPassword(passwordEncode);

        userDomainService.save(user);

        redisInfrastructureService.deleteObject(key);

        tokenAppService.revokeAll(user.getId());

        return null;
    }

    @Override
    public String googleAuthorizationUrl() {
        String state = randomToken();
        String nonce = randomToken();
        String codeVerifier = randomToken();

        redisInfrastructureService.setToken(generateGoogleKeyRedis(state), nonce + ":" + codeVerifier,
                Duration.ofMinutes(10));

        return googleGatewayService.authorizationUrl(state, nonce, codeVerifier);
    }

    @Override
    public SignInResponse loginGoogle(String code, String state) {
        String key = generateGoogleKeyRedis(state);
        String stored = redisInfrastructureService.getString(key);
        redisInfrastructureService.deleteObject(key);

        if (stored == null) {
            throw new BadCredentialsException("Google login expired, please try again");
        }

        String[] nonceAndVerifier = stored.split(":");
        GoogleUserInfo google = googleGatewayService.exchangeAndVerify(code, nonceAndVerifier[0], nonceAndVerifier[1]);

        User user = userDomainService.findByEmail(google.email());

        if (user == null) {
            user = userDomainService.save(User.builder()
                    .username(google.email())
                    .email(google.email())
                    .password(passwordEncoder.encode(randomToken()))
                    .status(1)
                    .roles(new ArrayList<>(List.of(roleRepository.findByKey("MEMBER"))))
                    .build());
        } else if (user.getStatus() == 0) {
            user.setStatus(1);
            user.setPassword(passwordEncoder.encode(randomToken()));
            userDomainService.save(user);
        } else if (user.getStatus() != 1) {
            throw new AccessDeniedException("User disabled");
        }
        return genToken(user);
    }

    @Override
    public InfoUserResponse infoUser(String jwt) {
        String userId = tokenAppService.validateAndGetUserId(jwt, 1);

        User user = userDomainService.findById(userId);

        return userMapper.toInfo(user);
    }

    @Override
    public SignInResponse changePassword(String jwt, String currentPassword, String newPassword) {
        String userId = tokenAppService.validateAndGetUserId(jwt, 1);
        guard("password:" + userId, Duration.ofMinutes(5));

        User user = userId == null ? null : userDomainService.findById(userId);

        if (user == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidInputException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userDomainService.save(user);
        tokenAppService.revokeAll(user.getId());
        return genToken(user);
    }

    @Override
    public SignInResponse refresh(String refreshToken) {
        String userId = tokenAppService.validateAndGetUserId(refreshToken, 2);
        User user = userId == null ? null : userDomainService.findById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new AccessDeniedException("Refresh token is invalid or expired");
        }
        return genToken(user);
    }

    @Override
    public Void deleteAccount(String jwt, String password) {
        String userId = tokenAppService.validateAndGetUserId(jwt, 1);

        guard("password:" + userId, Duration.ofMinutes(5));

        User user = userId == null ? null : userDomainService.findById(userId);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidInputException("Password is incorrect");
        }

        String tag = "deleted-" + user.getId();
        user.setStatus(2);
        user.setUsername(tag);
        user.setEmail(tag + "@deleted.local");
        user.setPhoneNumber(null);
        user.setPassword(passwordEncoder.encode(randomToken()));
        userDomainService.save(user);
        tokenAppService.revokeAll(user.getId());
        return null;

    }

    private void setOutboxEvent(String code, String token, User user, String eventType) {
        String messageId = UuidCreator.getTimeOrderedEpoch().toString();

        EmailMQMessage message = new EmailMQMessage(
                token, messageId, eventType, user.getEmail(), code, null, System.currentTimeMillis());

        OutboxEvent event = OutboxEvent.builder()
                .aggregateId(token)
                .eventType("SEND_EMAIL")
                .payload(JSON.toJSONString(message))
                .status(0)
                .createdAt(LocalDateTime.now(ZoneId.systemDefault()))
                .build();

        outboxEventRepository.save(event);
    }

    private String generateKeyRedis(String key, String email) {
        return "VERIFY:" + email + ":" + key + ":EMAIL";
    }

    private String generateGoogleKeyRedis(String state) {
        return "OAUTH:GOOGLE:" + state;
    }

    private final SecureRandom secureRandom = new SecureRandom();

    private String generateCode() {
        StringBuilder stringBuilder = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            int index = secureRandom.nextInt(CHARACTERS.length());
            stringBuilder.append(CHARACTERS.charAt(index));
        }

        return stringBuilder.toString();
    }

    private User checkEmailAndCode(String email, String code, int status) {
        guard("otp:" + email.toLowerCase(), Duration.ofMinutes(5));

        User user = userDomainService.findByEmail(email);

        if (user == null) {
            log.error("User {} does not exist", email);
            throw new DataIntegrityViolationException("User not found");
        }

        if (user.getStatus() != status) {
            log.error("User {} has been disabled", email);
            throw new DataIntegrityViolationException("User is already in use");
        }

        String key = generateKeyRedis(code, email);
        String storageRedis = redisInfrastructureService.getString(key);

        if (storageRedis == null || !storageRedis.equals(code)) {
            log.error("Invalid code: {}", code);
            throw new DataIntegrityViolationException("Invalid code");
        }

        return user;
    }

    private String randomToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void guard(String key, Duration window) {
        RateLimiterService.Result result = rateLimiterService.tryAcquire(key, 5, window);

        if (!result.isAllowed()) {
            throw new RateLimitExceededException(result.retryAfterSeconds());
        }
    }
}
