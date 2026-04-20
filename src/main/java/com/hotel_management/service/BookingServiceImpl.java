package com.hotel_management.service;

import com.hotel_management.dto.request.BookingRequest;
import com.hotel_management.dto.response.BookingMailResponse;
import com.hotel_management.dto.response.BookingResponse;
import com.hotel_management.entity.Booking;
import com.hotel_management.entity.Room;
import com.hotel_management.entity.User;
import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.mapper.BookingMapper;
import com.hotel_management.repository.BookingRepository;
import com.hotel_management.repository.RoomRepository;
import com.hotel_management.repository.UserRepository;
import com.hotel_management.specification.BookingSpecification;
import com.hotel_management.utils.TokenGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public String saveBooking(Long roomId, UUID userId, BookingRequest request) {
        try {
            if (request.getCheckOutDate().isBefore(request.getCheckInDate())) {
                throw new BusinessException(ErrorCode.MISMATCH_DATE);
            }
            Room room = roomRepository.findById(roomId).orElseThrow(() ->
                    new BusinessException(ErrorCode.ROOM_NOT_FOUND));
            User user = userRepository.findById(userId).orElseThrow(() ->
                    new BusinessException(ErrorCode.USER_NOT_FOUND));

            List<Booking> existingBookings = room.getBookings();

            if (!roomIsAvailable(request, existingBookings)) {
                throw new BusinessException(ErrorCode.ROOM_NOT_AVAILABLE);
            }

            Booking booking = BookingMapper.mapBookingRequestToBooking(request);
            booking.setRoom(room);
            booking.setUser(user);
            final String confirmationCode = TokenGenerator.generateRandomConfirmationCode();
            booking.setBookingConfirmationCode(confirmationCode);
            Booking savedBooking = bookingRepository.save(booking);
            emailService.sendBookingInformation(
                    BookingMailResponse.builder()
                            .bookingConfirmationCode(savedBooking.getBookingConfirmationCode())
                            .checkInData(savedBooking.getCheckInDate())
                            .checkOutData(savedBooking.getCheckOutDate())
                            .totalNumberOfGuest(savedBooking.getTotalNumberOfGuest())
                            .roomType(room.getRoomType())
                            .toEmail(user.getEmail())
                            .fullName(user.getFullName())
                            .price(room.getPrice())
                            .build()
            );
            return confirmationCode;
        } catch (Exception exception) {
            throw new IllegalArgumentException(exception.getMessage());
        }
    }

    @Override
    public BookingResponse findBookingByConfirmationCode(String confirmationCode) {
        Booking booking = bookingRepository.findByBookingConfirmationCode(confirmationCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.BOOKING_NOT_FOUND));
        return BookingMapper.mapBookingEntityToBookingResponsePlusBookedRoom(booking, true);
    }

    @Override
    public List<BookingResponse> getAllBookings(
            Pageable pageable,
            LocalDate checkInDate,
            LocalDate checkOutTime
    ) {
        Specification<Booking> bookingSpecification = BookingSpecification
                .getSpecification(checkInDate, checkOutTime);
        return bookingRepository.findAll(bookingSpecification,pageable)
                .stream().map(BookingMapper::mapBookingEntityToBookingResponse).toList();
    }

    @Override
    public boolean cancelBooking(UUID bookingId) {
        bookingRepository.delete(bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BOOKING_NOT_FOUND)));
        return true;
    }

    private boolean roomIsAvailable(BookingRequest bookingRequest, List<Booking> existingBookings) {
        return existingBookings.stream()
                .noneMatch(existingBooking ->
                        bookingRequest.getCheckInDate().isBefore(existingBooking.getCheckOutDate()) &&
                                bookingRequest.getCheckOutDate().isAfter(existingBooking.getCheckInDate())
                );
    }
}