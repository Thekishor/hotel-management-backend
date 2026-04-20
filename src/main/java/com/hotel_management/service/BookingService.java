package com.hotel_management.service;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.response.BookingResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BookingService {

    String saveBooking(Long roomId, UUID userId, BookingRequest request);

    BookingResponse findBookingByConfirmationCode(String confirmationCode);

    List<BookingResponse> getAllBookings(Pageable pageable, LocalDate checkInDate, LocalDate checkOutDate);

    boolean cancelBooking(UUID bookingId);
}
