package com.hotel_management.dto.record;
import com.hotel_management.dto.response.UserResponse;

public record AuthResult(String accessToken, String refreshToken, UserResponse userResponse) {
}