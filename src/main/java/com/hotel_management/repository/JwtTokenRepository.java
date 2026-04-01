package com.hotel_management.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
@RequiredArgsConstructor
public class JwtTokenRepository {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String ACCESS_TOKEN_KEY_PREFIX = "user:access:";
    private static final String REFRESH_TOKEN_KEY_PREFIX = "user:refresh:";

    private static final String ACCESS_BLACKLIST_PREFIX = "blacklist:access:";
    private static final String REFRESH_BLACKLIST_PREFIX = "blacklist:refresh:";

    @Value("${app.security.jwt.access-token.expiration}")
    private long accessTokenExpirationTime;

    @Value("${app.security.jwt.refresh-token.expiration}")
    private long refreshTokenExpirationTime;

    public void storeToken(
            String username,
            String accessToken,
            String refreshToken
    ) {
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        storeTokenInRedis(accessKey, accessToken, accessTokenExpirationTime);

        String refreshKey = REFRESH_TOKEN_KEY_PREFIX + username;
        storeTokenInRedis(refreshKey, refreshToken, refreshTokenExpirationTime);
    }

    private void storeTokenInRedis(String key, String token, long expirationTime) {
        redisTemplate.opsForValue().set(key, token, expirationTime, TimeUnit.MILLISECONDS);
    }

    public String getAccessToken(String username) {
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        return getToken(accessKey);
    }

    public String getRefreshToken(String username) {
        String refreshKey = REFRESH_TOKEN_KEY_PREFIX + username;
        return getToken(refreshKey);
    }

    private String getToken(String key) {
        Object object = redisTemplate.opsForValue().get(key);
        return objectMapper.convertValue(object, String.class);
    }

    public void removeAllTokens(String username) {
        String accessToken = getAccessToken(username);
        String refreshToken = getRefreshToken(username);

        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        String refreshKey = REFRESH_TOKEN_KEY_PREFIX + username;

        redisTemplate.delete(accessKey);
        redisTemplate.delete(refreshKey);

        if (accessToken != null) {
            String accessBlackListKey = ACCESS_BLACKLIST_PREFIX + accessToken;
            blackListToken(accessBlackListKey, accessTokenExpirationTime);
        }

        if (refreshToken != null) {
            String refreshBlackListKey = REFRESH_BLACKLIST_PREFIX + refreshToken;
            blackListToken(refreshBlackListKey, refreshTokenExpirationTime);
        }
    }

    public boolean isRefreshTokenBlockListed(String token) {
        String key = REFRESH_BLACKLIST_PREFIX + token;
        // Boolean = true/false/null, boolean = true/false
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public boolean isAccessTokenBlockListed(String token) {
        String key = ACCESS_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private void blackListToken(String blackListKey, long expiration) {
        redisTemplate.opsForValue().set(
                blackListKey,
                "blacklisted",
                expiration,
                TimeUnit.MILLISECONDS
        );
    }

    public void removeAccessToken(String username) {
        String accessToken = getAccessToken(username);
        String accessKey = ACCESS_TOKEN_KEY_PREFIX + username;
        redisTemplate.delete(accessKey);

        String accessBlackListKey = ACCESS_BLACKLIST_PREFIX + accessToken;
        blackListToken(accessBlackListKey, accessTokenExpirationTime);
    }
}
