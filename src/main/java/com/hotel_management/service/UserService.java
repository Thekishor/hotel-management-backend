package com.hotel_management.service;

import com.hotel_management.dto.record.AuthResponse;
import com.hotel_management.dto.record.AuthResult;
import com.hotel_management.dto.request.*;
import com.hotel_management.dto.response.UserResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse registerUser(UserRequest request);

    AuthResult loginUser(AuthRequest request);

    List<UserResponse> getAllUsers(Pageable pageable, List<String> roles, String fullName, Date createdDate, Date lastModifiedDate);

    UserResponse getUserBookingHistory(UUID userId);

    boolean deleteUser(UUID userId);

    UserResponse getUserById(UUID userId);

    UserResponse findByEmail(String email);

    UserResponse getLoggedInUser();

    AuthResult refreshToken(RefreshRequest refreshRequest);

    void updateProfileInfo(ProfileUpdateRequest request, UUID userId);

    void changePassword(ChangedPasswordRequest request);

    boolean activatedProfile(String token);

    List<UserResponse> isEmailVerified(PageRequest pageRequest);

    void generateResetPasswordToken(String email);

    boolean validateResetPasswordToken(String token, ResetPasswordRequest resetPasswordRequest);

    void logout();
}
