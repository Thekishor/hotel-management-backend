package com.hotel_management.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    USER_NOT_FOUND("USER_NOT_FOUND", "No account found with this email.", HttpStatus.NOT_FOUND),
    USERNAME_NOT_FOUND("USERNAME_NOT_FOUND", "Username not found.", HttpStatus.NOT_FOUND),
    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "An account with this email already exists.", HttpStatus.BAD_REQUEST),
    PHONE_ALREADY_EXISTS("PHONE_ALREADY_EXISTS", "An account with this phone number already exists.", HttpStatus.BAD_REQUEST),
    BAD_CREDENTIALS("BAD_CREDENTIALS", "Invalid email or password. Please try again later", HttpStatus.UNAUTHORIZED),
    INTERNAL_EXCEPTION("INTERNAL_EXCEPTION", "Internal server error.", HttpStatus.INTERNAL_SERVER_ERROR),
    MISMATCH_PASSWORD("MISMATCH_PASSWORD", "Passwords do not match.", HttpStatus.BAD_REQUEST),
    CHANGE_PASSWORD_MISMATCH("CHANGE_PASSWORD_MISMATCH", "New password and Confirm new password are not the same.", HttpStatus.BAD_REQUEST),
    INVALID_CURRENT_PASSWORD("INVALID_CURRENT_PASSWORD", "Current password is invalid.", HttpStatus.BAD_REQUEST),
    PASSWORD_MISMATCH("PASSWORD_MISMATCH", "The new password must be different from the current password.", HttpStatus.CONFLICT),
    INVALID_TOKEN("INVALID_TOKEN", "Invalid token type.", HttpStatus.BAD_REQUEST),
    INVALID_REFRESH_TOKEN("INVALID_REFRESH_TOKEN", "Refresh token expired.", HttpStatus.BAD_REQUEST),
    BOOKING_NOT_FOUND("BOOKING_NOT_FOUND", "Booking not found.", HttpStatus.NOT_FOUND),
    ROOM_NOT_FOUND("ROOM_NOT_FOUND", "Room not found.", HttpStatus.NOT_FOUND),
    MISMATCH_DATE("MISMATCH_DATE", "Check in date must come after check out date.", HttpStatus.BAD_REQUEST),
    ROOM_NOT_AVAILABLE("ROOM_NOT_AVAILABLE", "Room not available for selected date range.", HttpStatus.NOT_FOUND),
    INVALID_FILE("INVALID_FILE", "Invalid file: extension is missing.", HttpStatus.BAD_REQUEST),
    ACTIVATION_TOKEN("ACTIVATION_TOKEN", "Activation token should not be null or empty.", HttpStatus.BAD_REQUEST),
    PASSWORD_RESET_TOKEN("PASSWORD_RESET_TOKEN", "Password Reset token should not be null or empty.", HttpStatus.BAD_REQUEST),
    BLACKLIST_TOKEN("BLACKLIST_TOKEN", "Token is blacklisted.", HttpStatus.BAD_REQUEST),
    INACTIVE_ACCOUNT("INACTIVE_ACCOUNT", "Account is inactive.", HttpStatus.BAD_REQUEST),
    EMAIL_UNVERIFIED("EMAIL_UNVERIFIED", "Email not verified.", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED("FILE_UPLOAD_FAILED", "Failed to upload file", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_EMPTY("FILE_EMPTY", "File is empty", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE("FILE_TOO_LARGE", "File size exceeded", HttpStatus.PAYLOAD_TOO_LARGE),
    FILE_DELETE_FAILED("FILE_DELETE_FAILED", "Failed to delete file", HttpStatus.INTERNAL_SERVER_ERROR),
    API_ENDPOINTS_NOT_FOUND("API_ENDPOINTS_NOT_FOUND", "API endpoint not found", HttpStatus.NOT_FOUND),
    ACCOUNT_TEMPORARILY_LOCKED("ACCOUNT_TEMPORARILY_LOCKED", "Your account is temporarily locked for 10 minutes due to multiple failed login attempts.", HttpStatus.LOCKED);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus status;
}
