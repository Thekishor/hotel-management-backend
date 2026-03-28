package com.hotel_management.mapper;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.request.ProfileUpdateRequest;
import com.hotel_management.dto.request.RoomRequest;
import com.hotel_management.dto.request.UserRequest;
import com.hotel_management.dto.response.BookingResponse;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.dto.response.UserResponse;
import com.hotel_management.entity.Booking;
import com.hotel_management.entity.Room;
import com.hotel_management.entity.User;

public class Mapper {

    private Mapper() {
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
                    mapBookingEntityToBookingResponsePlusBookedRoom(booking, false)).toList());
        }
        return userResponse;
    }

    public static BookingResponse mapBookingEntityToBookingResponsePlusBookedRoom(
            Booking booking,
            boolean mapUser
    ) {
        BookingResponse bookingResponse = BookingResponse.builder()
                .id(booking.getId())
                .checkInData(booking.getCheckInDate())
                .checkOutData(booking.getCheckOutDate())
                .numberOfAdults(booking.getNumberOfAdults())
                .numberOfChildren(booking.getNumberOfChildren())
                .totalNumberOfGuest(booking.getTotalNumberOfGuest())
                .bookingConfirmationCode(booking.getBookingConfirmationCode())
                .build();

        if (mapUser) {
            bookingResponse.setUserResponse(Mapper.mapUserEntityToUserResponse(booking.getUser()));
        }

        if (booking.getRoom() != null) {
            RoomResponse roomResponse = RoomResponse.builder()
                    .id(booking.getRoom().getId())
                    .roomType(booking.getRoom().getRoomType())
                    .price(booking.getRoom().getPrice())
                    .imgUrl(booking.getRoom().getImgUrl())
                    .description(booking.getRoom().getDescription())
                    .build();
            bookingResponse.setRoomResponse(roomResponse);
        }
        return bookingResponse;
    }

    public static Room mapRoomRequestToRoomEntity(RoomRequest request) {
        return Room.builder()
                .roomType(request.getRoomType())
                .price(request.getPrice())
                .description(request.getDescription())
                .build();
    }

    public static RoomResponse mapRoomEntityToRoomResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomType(room.getRoomType())
                .price(room.getPrice())
                .imgUrl(room.getImgUrl())
                .description(room.getDescription())
                .build();
    }

    public static RoomResponse mapRoomEntityToRoomResponsePlusBookings(Room room) {
        RoomResponse roomResponse = RoomResponse.builder()
                .id(room.getId())
                .roomType(room.getRoomType())
                .price(room.getPrice())
                .imgUrl(room.getImgUrl())
                .description(room.getDescription())
                .build();

        if (room.getBookings() != null) {
            roomResponse.setBookingResponses(room.getBookings().stream().map(Mapper::mapBookingEntityToBookingResponse).toList());
        }
        return roomResponse;
    }

    public static BookingResponse mapBookingEntityToBookingResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .checkInData(booking.getCheckInDate())
                .checkOutData(booking.getCheckOutDate())
                .numberOfAdults(booking.getNumberOfAdults())
                .numberOfChildren(booking.getNumberOfChildren())
                .totalNumberOfGuest(booking.getTotalNumberOfGuest())
                .bookingConfirmationCode(booking.getBookingConfirmationCode())
                .build();
    }

    public static Booking mapBookingRequestToBooking(BookingRequest request) {
        return Booking.builder()
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .numberOfAdults(request.getNumberOfAdults())
                .numberOfChildren(request.getNumberOfChildren())
                .build();
    }
}
