package com.hotel_management.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UserRequest {

    @NotBlank(message = "FullName is required")
    @Size(
            max = 50,
            message = "FullName should not exceed 50 characters"
    )
    @Schema(example = "Kishor Pandey")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(example = "kishorpandey982@gmail.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*\\W).{8,20}$",
            message = "Password must include uppercase, lowercase, number, " +
                    "special character, and be at least 8 characters long"
    )
    @Schema(example = "Kishor65473@@##")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^9[78]\\d{8}$",
            message = "Phone number must be start with 97 or 98 and be exactly 10 digits"
    )
    @Schema(example = "9867234567")
    private String phoneNumber;
}
