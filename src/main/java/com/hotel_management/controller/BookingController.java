package com.hotel_management.controller;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.response.ApiResponse;
import com.hotel_management.dto.response.BookingResponse;
import com.hotel_management.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/{roomId}/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_USER')")
    public ResponseEntity<ApiResponse<String>> saveBookings(
            @PathVariable Long roomId,
            @PathVariable UUID userId,
            @Valid @RequestBody BookingRequest request
    ) {

        String confirmationCode = bookingService.saveBooking(roomId, userId, request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Room booking successfully",
                        confirmationCode)
                );
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBooking(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) LocalDate checkInDate,
            @RequestParam(required = false) LocalDate checkOutDate
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        List<BookingResponse> bookingResponses = bookingService.getAllBookings(
                PageRequest.of(pageNo - 1, pageSize, sort),
                checkInDate,
                checkOutDate
        );

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Bookings fetched successfully",
                        bookingResponses
                ));
    }

    @GetMapping("/{confirmation}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingByConfirmationCode(
            @PathVariable String confirmation
    ) {

        BookingResponse bookingResponse = bookingService.
                findBookingByConfirmationCode(confirmation);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.successWithData(
                        "Booking fetched successfully with confirmation code",
                        bookingResponse)
                );
    }

    @DeleteMapping("/cancel/{bookingId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteBooking(
            @PathVariable UUID bookingId) {

        boolean isCanceled = bookingService.cancelBooking(bookingId);

        if (isCanceled) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ApiResponse.success("Booking canceled successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(
                            "Unable to cancel booking information",
                            500)
                    );
        }
    }

}
