package com.hotel_management.dto.record;
import com.hotel_management.dto.response.UserResponse;

public record AuthResponse(String accessToken, UserResponse userResponse) {
}
