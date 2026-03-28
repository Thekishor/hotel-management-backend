package com.hotel_management.mapper;

import com.hotel_management.dto.request.RoomRequest;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.entity.Room;

public class RoomMapper {

    private RoomMapper() {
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
            roomResponse.setBookingResponses(room.getBookings().stream().map(BookingMapper::mapBookingEntityToBookingResponse).toList());
        }
        return roomResponse;
    }

}
