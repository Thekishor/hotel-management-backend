package com.hotel_management.controller;

import com.hotel_management.dto.record.AuthResponse;
import com.hotel_management.dto.record.AuthResult;
import com.hotel_management.dto.request.*;
import com.hotel_management.dto.response.ApiResponse;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/auth")
@Slf4j
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(
            @Valid @RequestBody UserRequest request) {

        UserResponse userResponse = userService.registerUser(request);

        log.info("Registered user: {}", userResponse);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.successWithData(
                        "Please check your email to verify your account",
                        userResponse
                ));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> activateProfile(
            @RequestParam("token") String token) {

        boolean isActivated = userService.activatedProfile(token);

        if (isActivated) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ApiResponse.success(
                            "Profile activated successfully"
                    ));
        } else {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(ApiResponse.error(
                            "Email verification link expired. Please sign up again",
                            410
                    ));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody AuthRequest authRequest
            ) {

        AuthResult authResult = userService.loginUser(authRequest);

        //adding refresh token inside http cookie only
        ResponseCookie responseCookie = ResponseCookie
                .from("refresh_token", authResult.refreshToken())
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofDays(5))
                .sameSite("Lax")
                .build();

        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.SET_COOKIE, responseCookie.toString())
                .body(ApiResponse.successWithData(
                        "Token generated successfully",
                        new AuthResponse(authResult.accessToken(), authResult.userResponse())
                ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshRequest refreshRequest) {

        AuthResult authResult = userService.refreshToken(refreshRequest);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Token generated successfully",
                        new AuthResponse(authResult.accessToken(), authResult.userResponse())
                ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Valid @RequestBody ResetPasswordModel resetPasswordModel
    ) {
        userService.generateResetPasswordToken(resetPasswordModel.getEmail());

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success(
                        "Password reset link sent to your email"
                ));
    }

    @PostMapping("/save-password")
    public ResponseEntity<ApiResponse<String>> savePassword(
            @RequestParam("token") String token,
            @Valid @RequestBody ResetPasswordRequest resetPasswordRequest
    ) {

        boolean success = userService.validateResetPasswordToken(token, resetPasswordRequest);

        if (success) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ApiResponse.success(
                            "Password change successfully"
                    ));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(
                        "Reset password link expired or invalid",
                        400
                ));
    }
}
