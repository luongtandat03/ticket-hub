/*
 * @ (#) AuthenticationController.java       1.0     9/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 9/21/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import vn.tphcm.ddd.application.dto.response.InfoUserResponse;
import vn.tphcm.ddd.application.dto.response.SignInResponse;
import vn.tphcm.ddd.application.dto.response.UserResponse;
import vn.tphcm.ddd.application.service.authentication.AuthenticationAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.*;
import vn.tphcm.ddd.controller.ratelimit.RateLimit;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/identity")
@Slf4j(topic = "AUTHENTICATION-CONTROLLER")
public class AuthenticationController {
    private final AuthenticationAppService authenticationAppService;

    @PostMapping("/auth/register")
    @RateLimit(limit = 10, windowSeconds = 60)
    public ApiResponse<UserResponse> register(@RequestBody CreationRequest request) {
        log.info("Received request to register a new user");

        return ApiResponse.<UserResponse>builder()
                .status(OK.value())
                .message("Successfully registered a new user. Check your email to confirm your registration")
                .data(authenticationAppService.register(request.getUsername(), request.getEmail(),
                        request.getPassword(), request.getPhoneNumber()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/login")
    public ApiResponse<SignInResponse> login(@RequestBody SignInRequest request) {
        log.info("Login with username or email or phone number: {}", request.getUsernameOrEmailOrPhoneNumber());

        return ApiResponse.<SignInResponse>builder()
                .status(OK.value())
                .message("Login successful")
                .data(authenticationAppService.login(request.getUsernameOrEmailOrPhoneNumber(), request.getPassword()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/confirm")
    public ApiResponse<SignInResponse> confirmCode(@RequestBody VerifyRequest request) {
        log.info("Confirm code with verify request: {}", request.getCode());

        return ApiResponse.<SignInResponse>builder()
                .status(OK.value())
                .data(authenticationAppService.confirmCode(request.getEmail(), request.getCode()))
                .message("Confirm code successful")
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/resend")
    public ApiResponse<Void> resendCode(@RequestBody EmailRequest request) {
        log.info("Resend code");

        return ApiResponse.<Void>builder()
                .status(OK.value())
                .message("Resend code successful")
                .data(authenticationAppService.resendCode(request.getEmail()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String authorization) {
        log.info("Logout request");

        String jwt = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;

        return ApiResponse.<Void>builder()
                .status(OK.value())
                .message("Logout successful")
                .data(authenticationAppService.logout(jwt))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/forgot-password")
    public ApiResponse<Void> forgotPassword(@RequestBody EmailRequest request) {
        log.info("Forgot password request");

        return ApiResponse.<Void>builder()
                .status(OK.value())
                .message("Forgot password successful")
                .data(authenticationAppService.forgotPassword(request.getEmail()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        log.info("Reset password request");

        return ApiResponse.<Void>builder()
                .status(OK.value())
                .message("Reset password successful")
                .data(authenticationAppService.resetPassword(request.getEmail(), request.getCode(),
                        request.getNewPassword()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @GetMapping("/auth/google/start")
    public ApiResponse<String> googleStart() {
        log.info("Google start request");

        return ApiResponse.<String>builder()
                .status(OK.value())
                .message("Google authorization url")
                .data(authenticationAppService.googleAuthorizationUrl())
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/google/callback")
    public ApiResponse<SignInResponse> googleCallback(@RequestBody GoogleLoginRequest request) {
        log.info("Google login request");

        return ApiResponse.<SignInResponse>builder()
                .status(OK.value())
                .message("Google login successful")
                .data(authenticationAppService.loginGoogle(request.getCode(), request.getState()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @GetMapping("/me")
    public ApiResponse<InfoUserResponse> infoForMe(@RequestHeader("Authorization") String authorization) {
        log.info("Get info of user request");

        String jwt = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;

        return ApiResponse.<InfoUserResponse>builder()
                .status(OK.value())
                .message("Get Info successful")
                .data(authenticationAppService.infoUser(jwt))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping("/auth/refresh")
    @RateLimit(limit = 30, windowSeconds = 60)
    public ApiResponse<SignInResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.<SignInResponse>builder()
                .status(OK.value())
                .message("Refresh token successful")
                .data(authenticationAppService.refresh(request.getRefreshToken()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PutMapping("/me/password")
    public ApiResponse<SignInResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader("Authorization") String authorization) {
        String jwt = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;

        return ApiResponse.<SignInResponse>builder()
                .status(OK.value())
                .message("Change password successful")
                .data(authenticationAppService.changePassword(jwt, request.getCurrentPassword(),
                        request.getNewPassword()))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @DeleteMapping("/me")
    public ApiResponse<Void> deleteMe(@Valid @RequestBody DeleteAccountRequest request,
            @RequestHeader("Authorization") String authorization) {
        String jwt = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;

        return ApiResponse.<Void>builder()
                .status(OK.value())
                .message("Delete account successful")
                .data(authenticationAppService.deleteAccount(jwt, request.getPassword()))
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
