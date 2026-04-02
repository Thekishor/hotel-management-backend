package com.hotel_management.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingMailResponse {

    private String bookingConfirmationCode;
    private LocalDate checkInData;
    private LocalDate checkOutData;
    private int totalNumberOfGuest;
    private String roomType;
    private String toEmail;
    private String firstName;
    private BigDecimal price;
}
