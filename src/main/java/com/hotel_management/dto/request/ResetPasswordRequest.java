package com.hotel_management.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ResetPasswordRequest {

    @NotBlank(message = "New password is required")
    @Size(
            min = 8,
            max = 20,
            message = "New password must be between 8 to 20 characters"
    )
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*\\W).{8,20}$",
            message = "Password must include uppercase, lowercase, number, special character, and be at least 8 characters long"
    )
    @Schema(example = "Kishor65473@@##")
    private String newPassword;

    @NotBlank(message = "Confirm new password is required")
    @Schema(example = "Kishor65473@@##")
    private String confirmPassword;
}
