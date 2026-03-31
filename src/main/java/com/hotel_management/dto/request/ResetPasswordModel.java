package com.hotel_management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ResetPasswordModel {

    @Email(message = "Enter a valid email address")
    @NotBlank(message = "Email Cannot be blank")
    private String email;
}
