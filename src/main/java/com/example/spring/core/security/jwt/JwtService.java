package com.example.spring.core.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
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
        this.signingKey = createSigningKey(base64Secret);
        this.accessTokenExpirationMs = accessTokenExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    private static SecretKey createSigningKey(String base64Secret) {
        final byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Secret);
        } catch (IllegalArgumentException e) {
            // исходную ошибку не передаём, чтобы части секрета не попали в лог
            throw new IllegalStateException("JWT_SECRET не является корректным Base64");
        }
        return Keys.hmacShaKeyFor(keyBytes); // пустой и короткий ключ отклонит
    }

    public String generateAccessToken(String email) {
        return buildToken(email, accessTokenExpirationMs, "access");
    }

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

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public Optional<String> extractEmailFromAccessToken(String token) {
        Claims claims = parseClaims(token);

        if (!"access".equals(claims.get("type", String.class))) {
            return Optional.empty();
        }
        return Optional.ofNullable(claims.getSubject());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}