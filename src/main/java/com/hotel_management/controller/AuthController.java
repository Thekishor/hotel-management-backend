package com.hotel_management.controller;

import com.hotel_management.dto.request.*;
import com.hotel_management.dto.response.AuthResponse;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/auth")
@Slf4j
public class AuthController {

    private static final String MESSAGE_KEY = "message";
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(@Valid @RequestBody UserRequest request) {
        UserResponse userResponse = userService.registerUser(request);
        log.info("Current register user information: {} {}", userResponse, LocalDateTime.now());
        return new ResponseEntity<>(Map.of(
                MESSAGE_KEY, "Please check your email to verify your account"
        ), HttpStatus.CREATED);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> activateProfile(@RequestParam("token") String token) {
        boolean isActivated = userService.activatedProfile(token);
        if (isActivated) {
            return ResponseEntity.ok("Profile activated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body("Email verification link expired. Please sign up again");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        AuthResponse authResponse = userService.loginUser(authRequest);
        return ResponseEntity.status(HttpStatus.OK).body(authResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest refreshRequest) {
        return ResponseEntity.ok(userService.refreshToken(refreshRequest));
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordModel resetPasswordModel
    ) {
        userService.generateResetPasswordToken(resetPasswordModel.getEmail());
        return new ResponseEntity<>(Map.of(
                MESSAGE_KEY, "Password reset link sent to your email"
        ), HttpStatus.OK);
    }

    @PostMapping("/savePassword")
    public ResponseEntity<Map<String, String>> savePassword(
            @RequestParam("token") String token,
            @Valid @RequestBody ResetPasswordRequest resetPasswordRequest
    ) {
        boolean success = userService.validateResetPasswordToken(token, resetPasswordRequest);
        if (success) {
            return new ResponseEntity<>(Map.of(
                    MESSAGE_KEY, "Password Change Successfully"
            ), HttpStatus.OK);
        }
        return new ResponseEntity<>(Map.of(
                MESSAGE_KEY, "Reset Password link expired or invalid"
        ), HttpStatus.BAD_REQUEST);
    }
}
