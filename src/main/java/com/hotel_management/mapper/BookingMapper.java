package com.hotel_management.mapper;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.response.BookingResponse;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.entity.Booking;

public class BookingMapper {

    private BookingMapper() {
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
            bookingResponse.setUserResponse(UserMapper.mapUserEntityToUserResponse(booking.getUser()));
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
