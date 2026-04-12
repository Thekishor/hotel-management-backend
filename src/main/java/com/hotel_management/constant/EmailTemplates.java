package com.hotel_management.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EmailTemplates {

    VERIFICATION_EVENT("verification-event.html", "Email Verification"),
    PASSWORD_RESET_EVENT("password-reset.html", "Reset Your Password"),
    BOOKING_EVENT("booking-event.html", "Booking Confirmation");

    private final String template;
    private final String subject;
}
