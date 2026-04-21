package com.hotel_management.security;

import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.service.BruteForceProtectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final BruteForceProtectionService bruteForceProtectionService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        final String username = authentication.getName();
        final String password = (String) authentication.getCredentials();

        if (bruteForceProtectionService.isBlocked(username)) {
            log.warn("Temporarily locked");
            throw new BusinessException(ErrorCode.ACCOUNT_TEMPORARILY_LOCKED);
        }

        CustomUserDetails customUserDetails =
                (CustomUserDetails) customUserDetailsService.loadUserByUsername(username);

        if (customUserDetails == null || !passwordEncoder
                .matches(password, customUserDetails.getPassword())
        ) {
            bruteForceProtectionService.loginFailed(username);
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }

        bruteForceProtectionService.loginSucceeded(username);

        return new UsernamePasswordAuthenticationToken(
                username,
                password,
                customUserDetails.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
