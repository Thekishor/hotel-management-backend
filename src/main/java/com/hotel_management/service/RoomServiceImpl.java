package com.hotel_management.service;

import com.hotel_management.dto.response.ImageResponse;
import com.hotel_management.dto.request.RoomRequest;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.entity.Room;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.repository.RoomRepository;
import com.hotel_management.mapper.RoomMapper;
import com.hotel_management.specification.RoomSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final FileServiceImpl cloudinaryFileService;

    @Override
    public RoomResponse addRoom(RoomRequest request, MultipartFile file) {
        try {
            ImageResponse imageResponse = cloudinaryFileService.uploadFile(file);
            Room room = RoomMapper.mapRoomRequestToRoomEntity(request);
            room.setImgUrl(imageResponse.getSecureUrl());
            room.setPublicId(imageResponse.getPublicId());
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
    public List<RoomResponse> getAllRooms(Pageable pageable, String roomType, BigDecimal price) {
        Specification<Room> roomSpecification = RoomSpecification
                .getSpecification(roomType, price);

        log.info("Room information: {}", roomSpecification);


        return roomRepository.findAll(roomSpecification, pageable)
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() ->
                new BusinessException(ErrorCode.ROOM_NOT_FOUND));
        cloudinaryFileService.deleteFile(room.getPublicId());
        roomRepository.delete(room);
        log.info("Room deleted successfully");
    }

    @Override
    public RoomResponse updateRoom(Long roomId, RoomRequest request, MultipartFile file) {
        try {
            ImageResponse imageResponse = null;
            if (file != null && !file.isEmpty()) {
                imageResponse = cloudinaryFileService.uploadFile(file);
            }
            Room room = roomRepository.findById(roomId).orElseThrow(() ->
                    new BusinessException(ErrorCode.ROOM_NOT_FOUND));
            if (request.getRoomType() != null) room.setRoomType(request.getRoomType());
            if (request.getPrice() != null) room.setPrice(request.getPrice());
            if (request.getDescription() != null) room.setDescription(request.getDescription());

            room.setImgUrl(Objects.requireNonNull(imageResponse).getSecureUrl());
            room.setPublicId(imageResponse.getPublicId());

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
    public List<RoomResponse> getAvailableRoomsByDateAndType(
            LocalDate checkInDate, LocalDate checkOutDate, String roomType) {

        return roomRepository.findAvailableRoomsByDatesAndTypes(checkInDate, checkOutDate, roomType)
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse).toList();
    }

    @Override
    public List<RoomResponse> getAllAvailableRooms() {
        return roomRepository.getAllAvailableRooms()
                .stream().map(RoomMapper::mapRoomEntityToRoomResponse).toList();
    }
}
