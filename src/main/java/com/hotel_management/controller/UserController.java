package com.hotel_management.controller;

import com.hotel_management.dto.request.ChangedPasswordRequest;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/getAllUser")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) List<String> roles,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) Date createdDate,
            @RequestParam(required = false) Date lastModifiedDate
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        List<UserResponse> users = userService.getAllUsers(
                PageRequest.of(pageNo - 1, pageSize, sort),
                roles,
                firstName,
                lastName,
                createdDate,
                lastModifiedDate
        );
        log.info("User information: {}", users.stream().map(UserResponse::getEmail).toList());
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("userId") UUID userId) {
        UserResponse userResponse = userService.getUserById(userId);
        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        userService.logout();
        return ResponseEntity.ok("You have been signed out");
    }

    @GetMapping("/isEmailVerified")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<UserResponse>> getEmailVerifiedUser(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize
    ) {
        List<UserResponse> emailVerified = userService
                .isEmailVerified(PageRequest.of(pageNo - 1, pageSize));
        return new ResponseEntity<>(emailVerified, HttpStatus.OK);
    }

    @GetMapping("/isAccountActive/{email}")
    public ResponseEntity<?> accountActive(@PathVariable("email") String email) {
        boolean isActivated = userService.isAccountActive(email);
        return isActivated ? ResponseEntity.ok(true) : ResponseEntity.ok(false);
    }

    @PostMapping("/changePassword")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody final ChangedPasswordRequest request) {
        userService.changePassword(request);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable("userId") UUID userId) {
        boolean isDeleted = userService.deleteUser(userId);
        if (isDeleted) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("User Deleted Successfully");
        } else {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unable to delete user");
        }
    }

    @GetMapping("/get-logged-in-profile-info")
    public ResponseEntity<UserResponse> getLoggedInProfileInfo() {
        UserResponse userResponse = userService.getLoggedInUser();
        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }

    @GetMapping("/get-user-booking/{userId}")
    public ResponseEntity<UserResponse> getUserBooking(@PathVariable("userId") UUID userId) {
        UserResponse userResponse = userService.getUserBookingHistory(userId);
        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }
}
