package com.hotel_management.utils;

public class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String[] OPENAPI_URLS = {
            "/api/v1/auth/**",
            "/v2/api-docs",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html",
    };

    public static final String[] ROOMS_URLS = {
            "api/v1/rooms/all",
             "api/v1/rooms/{roomId}",
            "api/v1/rooms/types",
            "api/v1/rooms/available",
             "api/v1/rooms/available/search"
    };
}
