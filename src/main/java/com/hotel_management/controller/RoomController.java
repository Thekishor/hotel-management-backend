package com.hotel_management.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel_management.dto.request.RoomRequest;
import com.hotel_management.dto.response.ApiResponse;
import com.hotel_management.dto.response.RoomResponse;
import com.hotel_management.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<RoomResponse>> addNewRoom(
            @Valid @RequestPart("room") String room,
            @RequestPart("file") MultipartFile file
    ) throws JsonProcessingException {

        RoomRequest roomRequest = objectMapper
                .readValue(room, RoomRequest.class);

        RoomResponse roomResponse = roomService.addRoom(roomRequest, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.successWithData(
                        "Room added successfully",
                        roomResponse)
                );
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAllRooms(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) String roomType,
            @RequestParam(required = false) BigDecimal price
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        List<RoomResponse> roomResponses = roomService.getAllRooms(
                PageRequest.of(pageNo - 1, pageSize, sort),
                roomType,
                price
        );

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Rooms fetched successfully",
                        roomResponses)
                );
    }

    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<String>>> getRoomsTypes() {

        List<String> roomTypes = roomService.getAllRoomTypes();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Rooms fetched successfully with their types",
                        roomTypes)
                );
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ApiResponse<RoomResponse>> getRoomById(
            @PathVariable Long roomId) {

        RoomResponse roomResponse = roomService.getRoomById(roomId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Room fetched successfully",
                        roomResponse)
                );
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailableRoom() {

        List<RoomResponse> availableRooms = roomService.getAllAvailableRooms();

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Available rooms fetched successfully",
                        availableRooms)
                );
    }

    @GetMapping("/available/search")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailableRoomsByDateAndType(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkInDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkOutDate,
            @RequestParam(required = false) String roomType
    ) {
        if (checkInDate == null || checkOutDate == null || roomType.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(
                            "Required fields: checkInDate, checkOutDate, roomType",
                            400)
                    );
        }

        List<RoomResponse> availableRoomsByDateAndType = roomService
                .getAvailableRoomsByDateAndType(checkInDate, checkOutDate, roomType);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Rooms fetched successfully",
                        availableRoomsByDateAndType)
                );
    }

    @PutMapping("/{roomId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(
            @PathVariable Long roomId,
            @Valid @RequestPart("room") RoomRequest roomRequest,
            @RequestPart("file") MultipartFile file
    ) {
        RoomResponse roomResponse = roomService
                .updateRoom(roomId, roomRequest, file);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Room updated successfully",
                        roomResponse)
                );
    }

    @DeleteMapping("/{roomId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteRoom(
            @PathVariable Long roomId) {

        roomService.deleteRoom(roomId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Room deleted successfully"));
    }

}
