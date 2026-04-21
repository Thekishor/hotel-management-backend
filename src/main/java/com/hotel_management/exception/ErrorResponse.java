package com.hotel_management.exception;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ErrorResponse {

    private String message;
    private String field;
    private String code;
}
