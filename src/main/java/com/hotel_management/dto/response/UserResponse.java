package com.hotel_management.dto.response;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class UserResponse {

    private UUID id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private List<String> role;

    @Builder.Default
    private List<BookingResponse> bookingResponses = new ArrayList<>();
}
