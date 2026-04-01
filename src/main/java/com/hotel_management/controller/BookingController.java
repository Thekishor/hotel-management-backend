package com.hotel_management.controller;

import com.hotel_management.dto.request.BookingRequest;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("book-room/{roomId}/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_USER')")
    public ResponseEntity<String> saveBookings(
            @PathVariable("roomId") Long roomId,
            @PathVariable("userId") UUID userId,
            @Valid @RequestBody BookingRequest request
    ) {
        String confirmationCode = bookingService.saveBooking(roomId, userId, request);
        return ResponseEntity.status(HttpStatus.OK).body(confirmationCode);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<BookingResponse>> getAllBooking(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) String search
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        List<BookingResponse> allBookings = bookingService.getAllBookings(
                PageRequest.of(pageNo-1, pageSize, sort)
        );
        return ResponseEntity.status(HttpStatus.OK).body(allBookings);
    }

    @GetMapping("/get-by-confirmation-code/{confirmationCode}")
    public ResponseEntity<BookingResponse> getBookingByConfirmationCode(
            @PathVariable("confirmationCode") String confirmationCode
    ) {
        BookingResponse booking = bookingService.findBookingByConfirmationCode(confirmationCode);
        return ResponseEntity.status(HttpStatus.OK).body(booking);
    }

    @DeleteMapping("/cancel/{bookingId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<?> deleteBooking(@PathVariable("bookingId") UUID bookingId) {
        boolean isCanceled = bookingService.cancelBooking(bookingId);
        if (isCanceled) {
            return ResponseEntity.status(HttpStatus.OK).body("Booking canceled successfully");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to cancel booking information");
        }
    }

}
