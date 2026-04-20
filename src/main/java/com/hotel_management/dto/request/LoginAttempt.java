package com.hotel_management.dto.request;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class LoginAttempt {

    private int failedAttemptCount;
    private long lastFailedAt;
    private boolean isActive;

}
