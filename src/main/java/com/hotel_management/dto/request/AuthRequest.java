package com.hotel_management.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(example = "kishorpandey982@gmail.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(example = "Kishor65473@@##")
    private String password;
}
