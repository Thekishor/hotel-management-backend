package com.hotel_management.controller;

import com.hotel_management.dto.request.ChangedPasswordRequest;
import com.hotel_management.dto.response.ApiResponse;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) List<String> roles,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) Date createdDate,
            @RequestParam(required = false) Date lastModifiedDate
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        List<UserResponse> userResponses = userService.getAllUsers(
                PageRequest.of(pageNo - 1, pageSize, sort),
                roles,
                fullName,
                createdDate,
                lastModifiedDate
        );

        log.info("User information: {}", userResponses);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Users fetched successfully",
                        userResponses)
                );
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable UUID userId) {

        UserResponse userResponse = userService.getUserById(userId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "User fetched successfully",
                        userResponse)
                );
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {

        userService.logout();
        ResponseCookie deleteCookie  = ResponseCookie.from("refresh_token", "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie .toString())
                .body(ApiResponse.success("Logged out successfully"));
    }

    @GetMapping("/verified")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getEmailVerifiedUser(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize
    ) {
        List<UserResponse> userResponses = userService
                .isEmailVerified(PageRequest.of(pageNo - 1, pageSize));

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Email verified users fetched successfully",
                        userResponses)
                );
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Valid @RequestBody final ChangedPasswordRequest request) {

        userService.changePassword(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Password changed successfully"));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable UUID userId) {

        boolean isDeleted = userService.deleteUser(userId);

        if (isDeleted) {
            return ResponseEntity.status(HttpStatus.GONE)
                    .body(ApiResponse.success("User deleted successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Unable to delete user", 500));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getLoggedInProfileInfo() {

        UserResponse userResponse = userService.getLoggedInUser();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "User fetched successfully",
                        userResponse)
                );
    }

    @GetMapping("/booking/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserBooking(
            @PathVariable UUID userId) {

        UserResponse userResponse = userService.getUserBookingHistory(userId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Booking fetched successfully",
                        userResponse)
                );
    }
}
