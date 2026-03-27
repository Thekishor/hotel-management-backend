package com.hotel_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangedPasswordRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Size(
            min = 6,
            max = 20,
            message = "New password must be between 6 to 20 characters"
    )
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*\\W).{6,20}$",
            message = "New password must include uppercase, lowercase, number, special character, and be at least 6 characters long"
    )
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    @Size(
            min = 6,
            max = 20,
            message = "Confirm password must be between 6 to 20 characters"
    )
    private String confirmNewPassword;
}
