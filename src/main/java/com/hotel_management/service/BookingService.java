package com.hotel_management.service;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.response.BookingResponse;

import java.util.List;
import java.util.UUID;

public interface BookingService {

    String saveBooking(Long roomId, UUID userId, BookingRequest request);

    BookingResponse findBookingByConfirmationCode(String confirmationCode);

    List<BookingResponse> getAllBookings();

    boolean cancelBooking(UUID bookingId);
}
