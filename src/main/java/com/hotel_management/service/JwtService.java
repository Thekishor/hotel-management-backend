package com.hotel_management.service;

import com.hotel_management.exception.BusinessException;
import com.hotel_management.exception.ErrorCode;
import com.hotel_management.repository.JwtTokenRepository;
import com.hotel_management.security.CustomUserDetails;
import com.hotel_management.security.CustomUserDetailsService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.function.Function;

@Service
@Slf4j
@RequiredArgsConstructor
public class JwtService {

    private static final String TOKEN_TYPE = "token_type";
    private static final String ROLE = "roles";
    private static final String USER_ID = "userId";

    @Value("${app.security.jwt.access-token.expiration}")
    private long accessTokenExpirationTime;

    @Value("${app.security.jwt.refresh-token.expiration}")
    private long refreshTokenExpirationTime;

    @Value("${app.security.jwt.secret.key}")
    private String secret;

    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenRepository jwtTokenRepository;

    public String generateAccessToken(final String username) {
        final Map<String, Object> claims = new HashMap<>();
        CustomUserDetails customUserDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(username);
        List<String> roles = customUserDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        claims.put(USER_ID, customUserDetails.getUserId());
        claims.put(ROLE, roles);
        claims.put(TOKEN_TYPE, "ACCESS_TOKEN");
        return buildToken(username, claims, accessTokenExpirationTime);
    }

    public String generateRefreshToken(final String username) {
        final Map<String, Object> claims = Map.of(TOKEN_TYPE, "REFRESH_TOKEN");
        return buildToken(username, claims, refreshTokenExpirationTime);
    }

    private String buildToken(String email, Map<String, Object> claims, long expiration) {
        return Jwts.builder()
                .header()
                .add("typ", "JWT")
                .and()
                .subject(email)
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignKey())
                .compact();
    }

    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractUserName(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaims(token, Claims::getExpiration);
    }

    public boolean validationToken(String token, UserDetails userDetails) {
        try {
            String userName = extractUserName(token);
            return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (SignatureException e) {
            log.error("Invalid JWT signature: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("Jwt token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String refreshAccessToken(final String refreshToken) {
        final Claims claims = extractAllClaims(refreshToken);
        if (!"REFRESH_TOKEN".equals(claims.get(TOKEN_TYPE))) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        if (isTokenExpired(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        if (jwtTokenRepository.isRefreshTokenBlockListed(refreshToken)) {
            throw new BusinessException(ErrorCode.BLACKLIST_TOKEN);
        }
        String userName = extractUserName(refreshToken);

        String repositoryRefreshToken = jwtTokenRepository.getRefreshToken(userName);

        if (repositoryRefreshToken == null || !repositoryRefreshToken.equals(refreshToken)) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        String accessToken = generateAccessToken(userName);

        jwtTokenRepository.removeAccessToken(userName);

        jwtTokenRepository.storeToken(
                userName,
                accessToken,
                refreshToken
        );

        return accessToken;
    }
}


