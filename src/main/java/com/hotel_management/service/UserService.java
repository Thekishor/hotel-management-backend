package com.hotel_management.service;

import com.hotel_management.dto.request.AuthRequest;
import com.hotel_management.dto.request.ProfileUpdateRequest;
import com.hotel_management.dto.request.RefreshRequest;
import com.hotel_management.dto.request.UserRequest;
import com.hotel_management.dto.response.AuthResponse;
import com.hotel_management.dto.response.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserResponse registerUser(UserRequest request);

    AuthResponse loginUser(AuthRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserBookingHistory(UUID userId);

    boolean deleteUser(UUID userId);

    UserResponse getUserById(UUID userId);

    UserResponse getLoggedInUser();

    AuthResponse refreshToken(RefreshRequest refreshRequest);

    void updateProfileInfo(ProfileUpdateRequest request, UUID userId);
}
