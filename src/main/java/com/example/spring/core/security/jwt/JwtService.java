package com.example.spring.core.security.jwt;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    public JwtService(
            @Value("${jwt.secret}") String base64Secret,
            @Value("${jwt.access-token-expiration-ms:900000}") long accessTokenExpirationMs, // 15 минут
            @Value("${jwt.refresh-token-expiration-ms:604800000}") long refreshTokenExpirationMs // 7 дней
    ) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    // 1. Генерация access-токена
    public String generateAccessToken(String email) {
        return buildToken(email, accessTokenExpirationMs, "access");
    }

    // 2. Генерация refresh-токена
    public String generateRefreshToken(String email) {
        return buildToken(email, refreshTokenExpirationMs, "refresh");
    }

    private String buildToken(String email, long expirationMs, String tokenType) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .claim("type", tokenType)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    // 3. Валидация с проверкой типа токена
    public boolean isAccessTokenValid(String token) {
        return isTokenValid(token, "access");
    }

    public boolean isRefreshTokenValid(String token) {
        return isTokenValid(token, "refresh");
    }

    private boolean isTokenValid(String token, String expectedType) {
        try {
            Claims claims = parseClaims(token);
            String type = claims.get("type", String.class);
            return expectedType.equals(type);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 4. Извлечение email
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public Optional<String> extractEmailFromAccessToken(String token) {
        Claims claims = parseClaims(token);

        if (!"access".equals(claims.get("type", String.class))) {
            return Optional.empty();
        }
        return Optional.ofNullable(claims.getSubject());
    }
}
