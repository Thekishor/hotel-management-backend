package com.hotel_management.controller;

import com.hotel_management.dto.request.ChangedPasswordRequest;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "User", description = "User API")
public class UserController {

    private final UserService userService;

    @GetMapping("/getAllUser")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("userId") UUID userId) {
        UserResponse userResponse = userService.getUserById(userId);
        return ResponseEntity.status(HttpStatus.OK).body(userResponse);
    }

    @GetMapping("/isEmailVerified")
    public ResponseEntity<List<UserResponse>> getEmailVerifiedUser() {
        List<UserResponse> emailVerified = userService.isEmailVerified();
        return new ResponseEntity<>(emailVerified, HttpStatus.OK);
    }

    @GetMapping("/isAccountActive/{email}")
    public ResponseEntity<?> accountActive(@PathVariable("email") String email) {
        boolean isActivated = userService.isAccountActive(email);
        return isActivated ? ResponseEntity.ok(true) : ResponseEntity.ok(false);
    }

    @PostMapping("/changePassword")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @Valid
            @RequestBody final ChangedPasswordRequest request
    ) {
        userService.changePassword(request);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable("userId") UUID userId) {
        boolean isDeleted = userService.deleteUser(userId);
        if (isDeleted) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("User Deleted Successfully");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unable to delete user");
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
