package com.hotel_management.exception;

import lombok.*;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ValidationError {

    private String field;
    private String message;

}
