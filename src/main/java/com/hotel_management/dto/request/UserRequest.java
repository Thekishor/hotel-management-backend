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

    @NotBlank(message = "Firstname is required")
    @Size(
            min = 3,
            max = 50,
            message = "Firstname must be between 3 to 50 characters long"
    )
    @Schema(example = "Kishor")
    private String firstName;

    @NotBlank(message = "Lastname is required")
    @Size(
            min = 3,
            max = 50,
            message = "Lastname must be between 3 to 50 characters long"
    )
    @Schema(example = "Pandey")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(example = "kishorpandey982@gmail.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(
            min = 6,
            max = 20,
            message = "Password must be between 6 to 20 characters"
    )
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*\\W).{6,20}$",
            message = "Password must include uppercase, lowercase, number, " +
                    "special character, and be at least 6 characters long"
    )
    @Schema(example = "Kishor65473@@##")
    private String password;

    @NotBlank(message = "PhoneNumber is required")
    @Size(min = 10, max = 10, message = "Phone number must be exactly 10 digits")
    @Pattern(
            regexp = "^9(7[012456]|8[0124568])\\d{7}$",
            message = "Invalid phone number"
    )
    @Schema(example = "+977 9867234567")
    private String phoneNumber;
}
