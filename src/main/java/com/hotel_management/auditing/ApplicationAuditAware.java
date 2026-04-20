package com.hotel_management.auditing;

import com.hotel_management.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public class ApplicationAuditAware implements AuditorAware<UUID> {

    @Value("${app.security.system.id}")
    private UUID systemId;

    @Override
    public Optional<UUID> getCurrentAuditor() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // UsernamePasswordAuthenticationToken  -> user logged in
        // AnonymousAuthenticationToken  -> user not logged in

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken
        ) {
            return Optional.of(systemId);
        }
        CustomUserDetails customUserDetails =
                (CustomUserDetails) authentication.getPrincipal();
        return Optional.ofNullable(customUserDetails.getUserId());
    }
}
