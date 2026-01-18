package com.tmtsk.login.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Provider
 * Generates JWT tokens with user information
 */
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    @Value("${jwt.secret:MyVerySecureSecretKeyForJWTTokenValidationThisShould32Chars}")
    private String secretKey;

    @Value("${jwt.expiration:86400000}")
    private long tokenExpiration;

    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshTokenExpiration;

    /**
     * Generate JWT Token
     */
    public String generateToken(String username, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        return createToken(claims, username, tokenExpiration);
    }

    /**
     * Generate Refresh Token
     */
    public String generateRefreshToken(String username, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("type", "refresh");
        return createToken(claims, username, refreshTokenExpiration);
    }

    /**
     * Create JWT Token
     */
    private String createToken(Map<String, Object> claims, String subject, long expirationTime) {
        try {
            long now = System.currentTimeMillis();
            Date issuedAt = new Date(now);
            Date expiresAt = new Date(now + expirationTime);

            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(issuedAt)
                    .setExpiration(expiresAt)
                    .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
                    .compact();
        } catch (Exception ex) {
            log.error("Error generating JWT token: {}", ex.getMessage());
            throw new RuntimeException("Failed to generate JWT token", ex);
        }
    }

    /**
     * Get Token Expiration Time
     */
    public long getTokenExpiration() {
        return tokenExpiration;
    }
}