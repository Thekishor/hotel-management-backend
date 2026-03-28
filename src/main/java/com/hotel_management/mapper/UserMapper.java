package com.hotel_management.mapper;

import com.hotel_management.dto.request.ProfileUpdateRequest;
import com.hotel_management.dto.request.UserRequest;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.entity.User;

public class UserMapper {

    private UserMapper() {
    }

    public static void mergeUserInfo(final User user, final ProfileUpdateRequest request) {
        if (request.getFirstName() != null && !user.getFirstName().equals(request.getFirstName())) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null && !user.getLastName().equals(request.getLastName())) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhoneNumber() != null && !user.getPhoneNumber().equals(request.getPhoneNumber())) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
    }

    public static User mapUserRequestToUserEntity(UserRequest request) {
        return User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(request.getPassword())
                .phoneNumber(request.getPhoneNumber())
                .build();
    }

    public static UserResponse mapUserEntityToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();
    }

    public static UserResponse mapUserEntityToUserResponsePlusUserBookingAndRoom(User user) {
        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .build();

        if (!user.getBookings().isEmpty()) {
            userResponse.setBookingResponses(user.getBookings().stream().map(booking ->
                    BookingMapper.mapBookingEntityToBookingResponsePlusBookedRoom(booking, false)).toList());
        }
        return userResponse;
    }
}
