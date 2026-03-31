package com.hotel_management.service;

import com.hotel_management.dto.request.RoomRequest;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.entity.Room;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.repository.BookingRepository;
import com.hotel_management.repository.RoomRepository;
import com.hotel_management.mapper.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final FileService fileService;

    @Override
    public RoomResponse addRoom(RoomRequest request, MultipartFile file) {
        try {
            String imgUrl = fileService.uploadFile(file);
            Room room = RoomMapper.mapRoomRequestToRoomEntity(request);
            room.setImgUrl(imgUrl);
            Room savedRoom = roomRepository.save(room);
            return RoomMapper.mapRoomEntityToRoomResponse(savedRoom);
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.INTERNAL_EXCEPTION);
        }
    }

    @Override
    public List<String> getAllRoomTypes() {
        return roomRepository.findDistinctRoomTypes();
    }

    @Override
    public List<RoomResponse> getAllRooms(Pageable pageable) {
        return roomRepository.findAll(pageable)
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() ->
                new BusinessException(ErrorCode.ROOM_NOT_FOUND));
        boolean isFileDeleted = fileService.deleteFile(room.getImgUrl());
        if (isFileDeleted) {
            roomRepository.delete(room);
        } else {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to delete the image");
        }
    }

    @Override
    public RoomResponse updateRoom(Long roomId, RoomRequest request, MultipartFile file) {
        try {
            String imgUrl = null;
            if (file != null && !file.isEmpty()) {
                imgUrl = fileService.uploadFile(file);
            }
            Room room = roomRepository.findById(roomId).orElseThrow(() ->
                    new BusinessException(ErrorCode.ROOM_NOT_FOUND));
            if (request.getRoomType() != null) room.setRoomType(request.getRoomType());
            if (request.getPrice() != null) room.setPrice(request.getPrice());
            if (request.getDescription() != null) room.setDescription(request.getDescription());
            if (imgUrl != null) room.setImgUrl(imgUrl);

            Room updatedRoom = roomRepository.save(room);
            return RoomMapper.mapRoomEntityToRoomResponse(updatedRoom);
        } catch (Exception exception) {
            throw new BusinessException(ErrorCode.INTERNAL_EXCEPTION);
        }
    }

    @Override
    public RoomResponse getRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() ->
                new BusinessException(ErrorCode.ROOM_NOT_FOUND));
        return RoomMapper.mapRoomEntityToRoomResponse(room);
    }

    @Override
    public List<RoomResponse> getAvailableRoomsByDateAndType(LocalDate checkInDate, LocalDate checkOutDate, String roomType) {
        return roomRepository.findAvailableRoomsByDatesAndTypes(checkInDate, checkOutDate, roomType)
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse).toList();
    }

    @Override
    public List<RoomResponse> getAllAvailableRooms() {
        return roomRepository.getAllAvailableRooms()
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse).toList();
    }
}
