package com.hotel_management.constant;

import lombok.Getter;

@Getter
public enum EmailTemplates {

    VERIFICATION_EVENT("verification-event.html", "Email Verification");

    private final String template;
    private final String subject;

    EmailTemplates(String template, String subject) {
        this.template = template;
        this.subject = subject;
    }
}
